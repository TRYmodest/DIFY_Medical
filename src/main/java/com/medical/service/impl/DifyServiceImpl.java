package com.medical.service.impl;

import com.medical.entity.*;
import com.medical.entity.dto.ReportDetailDTO;
import com.medical.entity.dto.ReportQueryDTO;
import com.medical.entity.dto.SubmitSuggestionDTO;
import com.medical.repository.MedicalReportRepository;
import com.medical.service.DifyService;
import com.medical.feign.DifyApiClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 业务实现：调用真实Dify API生成报告
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DifyServiceImpl implements DifyService {

    // 注入Feign客户端（调用Dify API）
    private final DifyApiClient difyApiClient;
    // 注入数据库访问接口
    private final MedicalReportRepository reportRepository;

    // 从配置文件读取Dify参数
    @Value("${dify.api.key}")
    private String difyApiKey; // Dify API密钥（Bearer Token）
    @Value("${dify.api.user}")
    private String difyUser; // Dify用户标识（如"medical-system-user"）

    @Override
    public DifyResponse generateReport(DifyRequest request) {
        try {
            // 1. 校验前端参数（inputs.describe不能为空）
            String patientData = request.getInputs().get("describe");
            if (patientData == null || patientData.trim().isEmpty()) {
                throw new IllegalArgumentException("患者检测数据不能为空");
            }
            log.info("收到患者检测数据：{}", patientData.substring(0, 50) + "...");

            // 2. 构建Dify API请求体
            DifyApiRequest difyApiRequest = new DifyApiRequest();
            difyApiRequest.setInputs(request.getInputs()); // 传递患者数据
            difyApiRequest.setUser(difyUser); // 设置Dify用户标识

            // 3. 调用Dify API（添加鉴权头）
            String authHeader = "Bearer " + difyApiKey;
            DifyApiResponse difyApiResponse = difyApiClient.runWorkflow(authHeader, difyApiRequest);
            log.info("Dify API调用成功，workflow_run_id：{}", difyApiResponse.getWorkflowRunId());

            // 4. 解析Dify响应（判断执行状态）
            DifyApiResponse.DifyData difyData = difyApiResponse.getData();
            if (!difyData.getStatus().contains("succeeded")) {
                // 执行失败（如额度不足、参数错误）
                String errorMsg = difyData.getError() != null ? difyData.getError() : "Dify Workflow执行失败";
                throw new RuntimeException("Dify API执行失败：" + errorMsg);
            }

            // 5. 获取Dify生成的报告内容
            String reportContent = difyData.getOutputs().getText();
            if (reportContent == null || reportContent.trim().isEmpty()) {
                throw new RuntimeException("Dify API未返回有效报告");
            }
            log.info("Dify生成报告长度：{}字符", reportContent.length());

            // 6. 保存报告到数据库
            MedicalReport medicalReport = new MedicalReport();
            medicalReport.setPatientData(patientData);
            medicalReport.setReportContent(reportContent);
            reportRepository.save(medicalReport);
            log.info("报告已保存到数据库，ID：{}", medicalReport.getId());

            // 7. 构建前端响应（符合前端预期格式）
            DifyResponse.Outputs outputs = new DifyResponse.Outputs(reportContent);
            DifyResponse.Data data = new DifyResponse.Data(medicalReport.getId(), outputs);
            // 获取报告id
            return new DifyResponse(data);

        } catch (FeignException e) {
            // 捕获Feign调用异常（如API密钥错误、网络问题）
            log.error("Dify API调用异常，状态码：{}，响应体：{}", e.status(), e.contentUTF8(), e);
            throw new RuntimeException("调用Dify服务失败：" + e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常（参数错误、数据库异常）
            log.error("生成报告异常", e);
            throw new RuntimeException("生成报告失败：" + e.getMessage());
        }
    }

    @Override
    public String submitSuggestion(SubmitSuggestionDTO dto) {
        try {
            // 1. 根据reportId查询数据库，确认报告存在
            Long reportId = dto.getReportId();
            Optional<MedicalReport> reportOptional = reportRepository.findById(reportId);

            if (reportOptional.isEmpty()) {
                log.warn("提交意见失败：报告ID:{} 不存在", reportId);
                throw new RuntimeException("报告不存在，请核对报告ID或重新生成报告");
            }

            // 2. 更新报告的suggestion字段
            MedicalReport report = reportOptional.get();
            report.setSuggestion(dto.getSuggestion()); // 设置医生意见

            // 3. 保存更新到数据库（覆盖原有suggestion，支持修改意见）
            reportRepository.save(report);
            log.info("报告ID:{} 已成功更新医生意见", reportId);

            // 4. 返回成功提示
            return "医生意见提交成功";

        } catch (RuntimeException e) {
            // 捕获业务异常（如报告不存在）
            log.error("提交医生意见失败：{}", e.getMessage());
            throw e; // 抛出异常，让Controller层处理响应
        } catch (Exception e) {
            // 捕获系统异常
            log.error("提交医生意见系统异常", e);
            throw new RuntimeException("服务器错误，提交意见失败，请重试");
        }
    }

    @Override
    public List<ReportDetailDTO> queryReports(ReportQueryDTO queryDTO) {
        try {
            List<MedicalReport> reports;

            // 1. 校验参数：必须提供reportId或name中的一个
            if (queryDTO.getReportId() == null && (queryDTO.getName() == null || queryDTO.getName().trim().isEmpty())) {
                throw new RuntimeException("请提供报告ID或患者姓名");
            }

            // 2. 优先按reportId精确查询（ID查询优先级高于姓名查询）
            if (queryDTO.getReportId() != null) {
                MedicalReport report = reportRepository.findById(queryDTO.getReportId())
                        .orElseThrow(() -> new RuntimeException("报告ID不存在"));
                reports = List.of(report); // 包装为列表
            }
            // 3. 按姓名模糊查询（在patientData中搜索包含姓名的记录）
            else {
                String name = queryDTO.getName().trim();
                reports = reportRepository.findByPatientDataContaining(name);
                if (reports.isEmpty()) {
                    log.info("未查询到包含姓名'{}'的报告", name);
                    return List.of(); // 返回空列表，不抛异常（模糊查询允许无结果）
                }
            }

            // 4. 转换为DTO列表返回
            return reports.stream().map(report -> {
                ReportDetailDTO dto = new ReportDetailDTO();
                dto.setId(report.getId());
                dto.setPatientData(report.getPatientData());
                dto.setReportContent(report.getReportContent());
                dto.setSuggestion(report.getSuggestion());
                dto.setCreatedAt(report.getCreatedBy());
                return dto;
            }).collect(Collectors.toList());

        } catch (RuntimeException e) {
            log.error("查询报告失败：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询报告系统异常", e);
            throw new RuntimeException("查询失败，请重试");
        }
    }
}