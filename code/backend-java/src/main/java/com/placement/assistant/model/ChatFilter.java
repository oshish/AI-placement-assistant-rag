package com.placement.assistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ChatFilter(
    @JsonProperty("company_name") String companyName,
    @JsonProperty("role_name") String roleName,
    @JsonProperty("batch") String batch,
    @JsonProperty("category") String category
) {}
