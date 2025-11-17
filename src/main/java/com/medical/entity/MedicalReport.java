package com.medical.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据库存储的报告实体
 */
@Data
@Entity
@Table(name = "medical_reports")
public class MedicalReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_data", columnDefinition = "TEXT")
    private String patientData; // 原始患者数据

    @Column(name = "report_content", nullable = false, columnDefinition = "TEXT")
    private String reportContent; // 生成的报告

    @Column(name = "suggestion", columnDefinition = "TEXT")
    private String suggestion; // 建议

    @Column(name = "created_by", nullable = false, updatable = false)
    private LocalDateTime createdBy;

    @PrePersist
    protected void onCreate() {
        createdBy = LocalDateTime.now();
    }
}