package com.placement.assistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record QuestionDocument(
    @JsonProperty("id") String id,
    @JsonProperty("text") String text,
    @JsonProperty("metadata") Map<String, Object> metadata,
    @JsonProperty("similarity_score") Double similarityScore,
    @JsonProperty("retrieval_mode") String retrievalMode
) {}
