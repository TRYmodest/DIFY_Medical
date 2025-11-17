package com.medical.entity.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.NonNull;

/**
 * 前端提交医生意见的参数
 */
@Data
@NoArgsConstructor
public class SubmitSuggestionDTO {
    // 报告ID（必须有，且对应数据库中存在的记录）
    @NonNull
    private Long reportId;

    // 医生意见（必须填写，不能是空字符串）
    private String suggestion;
}