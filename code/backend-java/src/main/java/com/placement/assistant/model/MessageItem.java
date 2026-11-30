package com.placement.assistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MessageItem(
    @JsonProperty("role") String role,
    @JsonProperty("content") String content
) {}
