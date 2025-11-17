package com.medical.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 报告详情DTO：包含患者数据、生成的报告、医生意见等完整信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportDetailDTO {
    private Long id; // 报告ID（即reportId）
    private String patientData; // 原始患者数据（如"患者张某，女，45岁..."）
    private String reportContent; // Dify生成的报告内容
    private String suggestion; // 医生意见（可能为null，若未提交）
    private LocalDateTime createdAt; // 报告生成时间
}