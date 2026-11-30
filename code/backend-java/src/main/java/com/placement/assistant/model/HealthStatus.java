package com.placement.assistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HealthStatus(
    @JsonProperty("status") String status,
    @JsonProperty("collection_count") long collectionCount,
    @JsonProperty("embedding_model") String embeddingModel,
    @JsonProperty("gemini_model") String geminiModel,
    @JsonProperty("gemini_configured") boolean geminiConfigured
) {}
