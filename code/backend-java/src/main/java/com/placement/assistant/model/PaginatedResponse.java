package com.placement.assistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record PaginatedResponse(
    @JsonProperty("items") List<QuestionDocument> items,
    @JsonProperty("total") int total,
    @JsonProperty("page") int page,
    @JsonProperty("page_size") int pageSize,
    @JsonProperty("total_pages") int totalPages,
    @JsonProperty("has_next") boolean hasNext,
    @JsonProperty("has_prev") boolean hasPrev
) {}
