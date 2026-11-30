package com.placement.assistant.controller;

import com.placement.assistant.model.ChatFilter;
import com.placement.assistant.model.ChatRequest;
import com.placement.assistant.model.ChatResponse;
import com.placement.assistant.model.QuestionDocument;
import com.placement.assistant.service.GeminiService;
import com.placement.assistant.service.RetrievalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final RetrievalService retrievalService;
    private final GeminiService geminiService;

    public ChatController(RetrievalService retrievalService, GeminiService geminiService) {
        this.retrievalService = retrievalService;
        this.geminiService = geminiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody ChatRequest request) {
        if (request.query() == null || request.query().trim().isBlank()) {
            return ResponseEntity.badRequest().body("Query cannot be empty or whitespace only.");
        }

        int topK = (request.topK() != null && request.topK() >= 1 && request.topK() <= 20) ? request.topK() : 5;
        ChatFilter f = request.filters();

        String company = f != null ? f.companyName() : null;
        String role = f != null ? f.roleName() : null;
        String batch = f != null ? f.batch() : null;
        String category = f != null ? f.category() : null;

        List<QuestionDocument> retrieved = retrievalService.retrieveSemantic(
                request.query(),
                topK,
                company,
                role,
                batch,
                category
        );

        ChatResponse response = geminiService.generateResponse(
                request.query(),
                retrieved,
                request.history()
        );

        return ResponseEntity.ok(response);
    }
}
