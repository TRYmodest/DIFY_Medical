package com.medical.service;

import com.medical.entity.dto.ReportDetailDTO;
import com.medical.entity.dto.ReportQueryDTO;
import com.medical.entity.dto.SubmitSuggestionDTO; // 提交意见的参数DTO
import com.medical.entity.DifyRequest;
import com.medical.entity.DifyResponse;

import java.util.List;

public interface DifyService {

    /**
     * 原有方法：调用Dify生成报告并保存到数据库
     * @param request 前端传递的患者数据
     * @return 包含reportId和报告内容的响应
     */
    DifyResponse generateReport(DifyRequest request);

    /**
     * 新增方法：提交医生意见并更新到数据库
     * @param dto 包含reportId和医生意见的参数
     * @return 操作结果（成功/失败提示）
     */
    String submitSuggestion(SubmitSuggestionDTO dto);

//    // 新增方法：查询报告详情
//    /**
//     * 查询报告详情
//     * @param reportId 报告ID
//     * @return 包含患者数据、报告内容、医生意见等的报告详情DTO
//     */
//    ReportDetailDTO getReportDetail(Long reportId);

    /**
     * 复合查询：根据ID精确查询或姓名模糊查询
     * @param queryDTO 包含reportId或name的查询条件
     * @return 符合条件的报告列表（ID查询返回单个元素列表，姓名查询返回多个）
     */
    List<ReportDetailDTO> queryReports(ReportQueryDTO queryDTO);
}