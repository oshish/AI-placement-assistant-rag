package com.placement.assistant.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.assistant.model.QuestionDocument;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DataIngestionService {

    private static final Logger logger = LoggerFactory.getLogger(DataIngestionService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final List<QuestionDocument> questionDocuments = new ArrayList<>();
    private final Map<String, QuestionDocument> questionMap = new ConcurrentHashMap<>();
    private final List<Map<String, Object>> companyRecords = new ArrayList<>();
    private final List<Map<String, Object>> experienceRecords = new ArrayList<>();

    @Value("${placement.data.questions-path:../backend/data/raw/interview_questions.json}")
    private String questionsPathConfig;

    @Value("${placement.data.experiences-path:../backend/data/raw/interview_experiences.json}")
    private String experiencesPathConfig;

    @PostConstruct
    public void init() {
        loadData();
    }

    private File resolveFile(String configPath) {
        File file = new File(configPath);
        if (file.exists()) {
            return file;
        }
        // Try resolving from project root
        String[] potentialPaths = {
            configPath,
            "code/backend/data/raw/" + Paths.get(configPath).getFileName(),
            "../code/backend/data/raw/" + Paths.get(configPath).getFileName(),
            "../../code/backend/data/raw/" + Paths.get(configPath).getFileName(),
            "/Users/oshishmadhan/Documents/college-projects/AI-placement-assistant-rag/code/backend/data/raw/" + Paths.get(configPath).getFileName()
        };
        for (String p : potentialPaths) {
            File f = new File(p);
            if (f.exists()) {
                return f;
            }
        }
        return file;
    }

    public synchronized void loadData() {
        questionDocuments.clear();
        questionMap.clear();
        companyRecords.clear();
        experienceRecords.clear();

        File qFile = resolveFile(questionsPathConfig);
        File expFile = resolveFile(experiencesPathConfig);

        logger.info("Loading questions data from: {}", qFile.getAbsolutePath());
        if (qFile.exists()) {
            try {
                List<Map<String, Object>> records = objectMapper.readValue(qFile, new TypeReference<>() {});
                companyRecords.addAll(records);

                for (Map<String, Object> rec : records) {
                    String recordId = (String) rec.getOrDefault("id", "unknown");
                    String companyName = (String) rec.getOrDefault("company_name", "");
                    String roleName = (String) rec.getOrDefault("role_name", "");
                    Object batchObj = rec.get("batch");
                    String batch = batchObj != null ? String.valueOf(batchObj) : "";

                    List<Map<String, Object>> questions = (List<Map<String, Object>>) rec.get("questions");
                    if (questions != null) {
                        for (int i = 0; i < questions.size(); i++) {
                            Map<String, Object> qObj = questions.get(i);
                            String qText = (String) qObj.getOrDefault("question", "");
                            if (qText == null || qText.isBlank()) {
                                continue;
                            }
                            String category = (String) qObj.getOrDefault("category", "technical");
                            if (category == null || category.isBlank()) {
                                category = "technical";
                            }

                            String qId = recordId + "_q" + i;
                            Map<String, Object> meta = new HashMap<>();
                            meta.put("company_name", companyName.trim());
                            meta.put("role_name", roleName.trim());
                            meta.put("batch", batch.trim());
                            meta.put("category", category.trim().toLowerCase());
                            meta.put("source_record_id", recordId);
                            meta.put("question_index", i);

                            QuestionDocument doc = new QuestionDocument(qId, qText.trim(), meta, 1.0, "exact_keyword");
                            questionDocuments.add(doc);
                            questionMap.put(qId, doc);
                        }
                    }
                }
                logger.info("Successfully loaded {} questions across {} company records.", questionDocuments.size(), companyRecords.size());
            } catch (IOException e) {
                logger.error("Failed to parse questions file: {}", e.getMessage(), e);
            }
        } else {
            logger.warn("Questions file does not exist at: {}", qFile.getAbsolutePath());
        }

        if (expFile.exists()) {
            try {
                List<Map<String, Object>> exps = objectMapper.readValue(expFile, new TypeReference<>() {});
                experienceRecords.addAll(exps);
                logger.info("Successfully loaded {} interview experiences.", experienceRecords.size());
            } catch (IOException e) {
                logger.error("Failed to parse experiences file: {}", e.getMessage(), e);
            }
        }
    }

    public List<QuestionDocument> getQuestionDocuments() {
        return Collections.unmodifiableList(questionDocuments);
    }

    public Optional<QuestionDocument> getQuestionById(String id) {
        return Optional.ofNullable(questionMap.get(id));
    }

    public List<Map<String, Object>> getCompanyRecords() {
        return Collections.unmodifiableList(companyRecords);
    }

    public List<Map<String, Object>> getExperienceRecords() {
        return Collections.unmodifiableList(experienceRecords);
    }
}
