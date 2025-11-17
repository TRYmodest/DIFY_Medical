package com.medical.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 响应实体类（对应前端需要的{data: {outputs: {text: "结果"}}}）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DifyResponse {
    // 外层data字段
    private Data data;

    /**
     * 内部data对象
     */
    @lombok.Data  // 新增此注解
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Data {
        private Long id; // 数据库id
        // outputs字段
        private Outputs outputs;
    }

    /**
     * outputs对象（包含text结果）
     */
    @lombok.Data  // 新增此注解
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Outputs {
        // 最终返回的文本结果
        private String text;
    }
}