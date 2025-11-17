package com.medical.feign;

import com.medical.entity.DifyApiRequest;
import com.medical.entity.DifyApiResponse;
import com.medical.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Feign客户端：声明式调用Dify API
 */
@FeignClient(
        name = "dify-api-client", // 客户端名称（自定义）
        url = "${dify.api.base-url}", // Dify API基础地址（从配置文件读取）
        configuration = FeignConfig.class // 关联Feign配置（超时/日志）
)
public interface DifyApiClient {

    /**
     * 调用Dify Workflow API（POST /workflows/run）
     * @param authorization 鉴权头（Bearer {API_KEY}）
     * @param request Dify API请求体
     * @return Dify API响应体（blocking模式）
     */
    @PostMapping("/workflows/run") // 接口路径（与Dify API一致）
    DifyApiResponse runWorkflow(
            @RequestHeader("Authorization") String authorization,
            @RequestBody DifyApiRequest request
    );
}