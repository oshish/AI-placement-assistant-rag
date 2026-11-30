package com.placement.assistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record ChatRequest(
    @JsonProperty("query") String query,
    @JsonProperty("filters") ChatFilter filters,
    @JsonProperty("history") List<MessageItem> history,
    @JsonProperty("top_k") Integer topK
) {}
