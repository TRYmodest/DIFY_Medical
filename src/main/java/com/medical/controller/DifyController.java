package com.medical.controller;

import com.medical.entity.DifyRequest;
import com.medical.entity.DifyResponse;
import com.medical.entity.dto.ReportDetailDTO;
import com.medical.entity.dto.ReportQueryDTO;
import com.medical.entity.dto.SubmitSuggestionDTO;
import com.medical.service.DifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 处理前端请求的控制器（对应前端的/api/call-dify）
 */
@RestController
@RequestMapping("/api")  // 统一前缀，与前端请求路径匹配
public class DifyController {

    @Autowired
    private DifyService difyService;

    /**
     * 接收前端的POST请求，调用Dify工作流并返回结果
     */
    @PostMapping("/call-dify")
    public DifyResponse handleDifyRequest(@RequestBody DifyRequest request) {
        // 调用服务层处理业务逻辑
        return difyService.generateReport(request);
    }

    @PostMapping("/reports/submit-suggestion")
    public ResponseEntity<String> submitSuggestion( @RequestBody SubmitSuggestionDTO dto) {
        try {
            String result = difyService.submitSuggestion(dto);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (RuntimeException e) {
            // 根据异常类型返回对应状态码
            if (e.getMessage().contains("报告不存在")) {
                return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportDetailDTO>> queryReports(ReportQueryDTO queryDTO) {
        try {
            List<ReportDetailDTO> result = difyService.queryReports(queryDTO);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("报告ID不存在")) {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
            if (e.getMessage().contains("请提供报告ID或患者姓名")) {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}