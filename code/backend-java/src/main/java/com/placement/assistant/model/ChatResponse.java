package com.placement.assistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record ChatResponse(
    @JsonProperty("query") String query,
    @JsonProperty("answer") String answer,
    @JsonProperty("sources") List<QuestionDocument> sources,
    @JsonProperty("mode") String mode,
    @JsonProperty("total_retrieved") int totalRetrieved
) {}
