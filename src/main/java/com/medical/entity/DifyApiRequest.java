package com.medical.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Dify API 的请求实体（POST /workflows/run）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DifyApiRequest {
    /**
     * 必传：前端传递的患者数据（如 { "describe": "患者检测结果..." }）
     */
    private Map<String, String> inputs;

    /**
     * 必传：响应模式（blocking=阻塞模式，streaming=流式模式）
     */
    private String response_mode = "blocking"; // 默认阻塞模式

    /**
     * 必传：唯一用户标识（用于Dify统计，可从前端传递或后端生成）
     */
    private String user;
}