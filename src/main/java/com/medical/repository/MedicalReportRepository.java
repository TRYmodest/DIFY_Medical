package com.medical.repository;

import com.medical.entity.MedicalReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicalReportRepository extends JpaRepository<MedicalReport, Long> {

    // 模糊查询：patientData中包含指定字符串（用于姓名查询）
    // 等价于 SQL: WHERE patient_data LIKE %name%
    List<MedicalReport> findByPatientDataContaining(String name);
}