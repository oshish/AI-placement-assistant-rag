package com.placement.assistant.controller;

import com.placement.assistant.model.PaginatedResponse;
import com.placement.assistant.model.QuestionDocument;
import com.placement.assistant.service.AnalyticsService;
import com.placement.assistant.service.DataIngestionService;
import com.placement.assistant.service.RetrievalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class QuestionController {

    private final RetrievalService retrievalService;
    private final DataIngestionService dataIngestionService;
    private final AnalyticsService analyticsService;

    public QuestionController(
            RetrievalService retrievalService,
            DataIngestionService dataIngestionService,
            AnalyticsService analyticsService
    ) {
        this.retrievalService = retrievalService;
        this.dataIngestionService = dataIngestionService;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/questions")
    public ResponseEntity<PaginatedResponse> listQuestions(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "page_size", defaultValue = "20") int pageSize,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "company", required = false) String company,
            @RequestParam(name = "role", required = false) String role,
            @RequestParam(name = "batch", required = false) String batch,
            @RequestParam(name = "category", required = false) String category
    ) {
        PaginatedResponse response = retrievalService.searchComprehensive(
                search,
                company,
                role,
                batch,
                category,
                page,
                pageSize
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/questions/{id}")
    public ResponseEntity<?> getQuestionById(@PathVariable("id") String id) {
        Optional<QuestionDocument> q = dataIngestionService.getQuestionById(id);
        if (q.isPresent()) {
            return ResponseEntity.ok(q.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("detail", "Question with ID '" + id + "' not found."));
        }
    }

    @GetMapping("/filters")
    public ResponseEntity<Map<String, Object>> getFilters() {
        return ResponseEntity.ok(analyticsService.getFilterOptions());
    }
}
