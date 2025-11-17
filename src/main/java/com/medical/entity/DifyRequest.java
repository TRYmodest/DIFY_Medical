package com.medical.entity;

import lombok.Data;
import java.util.Map;

/**
 * 接收前端传递的参数（对应前端的{inputs: {describe: "..."}}）
 */
@Data  // Lombok注解，自动生成getter/setter
public class DifyRequest {
    // 前端请求体中的inputs字段（键为字符串，值为字符串，如"describe" -> "患者细胞检测结果..."）
    private Map<String, String> inputs;
}