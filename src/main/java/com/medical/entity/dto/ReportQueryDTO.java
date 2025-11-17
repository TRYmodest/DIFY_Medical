package com.medical.entity.dto;

import lombok.Data;

/**
 * 报告查询参数DTO：支持ID精确查询或姓名模糊查询
 */
@Data
public class ReportQueryDTO {
    private Long reportId; // 报告ID（精确查询，非必填）
    private String name;   // 患者姓名（模糊查询，非必填）
}