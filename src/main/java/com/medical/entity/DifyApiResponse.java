package com.medical.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Dify API返回的响应实体
 */
@Data
public class DifyApiResponse {
    private String task_id;

    @JsonProperty("workflow_run_id")
    private String workflowRunId;

    private DifyData data;

    @Data
    public static class DifyData {
        private String id;

        @JsonProperty("workflow_id")
        private String workflowId;

        private String status;
        private DifyOutputs outputs;
        private String error;

        @JsonProperty("elapsed_time")
        private double elapsedTime;

        @JsonProperty("total_tokens")
        private int totalTokens;

        @JsonProperty("total_steps")
        private int totalSteps;

        @JsonProperty("created_at")
        private long createdAt;

        @JsonProperty("finished_at")
        private long finishedAt;
    }

    @Data
    public static class DifyOutputs {
        private String text;
    }
}
