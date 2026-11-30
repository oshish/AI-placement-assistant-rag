package com.placement.assistant.controller;

import com.placement.assistant.model.HealthStatus;
import com.placement.assistant.service.DataIngestionService;
import com.placement.assistant.service.GeminiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final DataIngestionService dataIngestionService;
    private final GeminiService geminiService;

    public HealthController(DataIngestionService dataIngestionService, GeminiService geminiService) {
        this.dataIngestionService = dataIngestionService;
        this.geminiService = geminiService;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthStatus> health() {
        long count = dataIngestionService.getQuestionDocuments().size();
        HealthStatus status = new HealthStatus(
                "healthy",
                count,
                "Apache Lucene BM25 / Vector Index (Java)",
                geminiService.getModelName(),
                geminiService.isConfigured()
        );
        return ResponseEntity.ok(status);
    }
}
