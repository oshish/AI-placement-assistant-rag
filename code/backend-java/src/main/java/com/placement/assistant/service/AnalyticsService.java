package com.placement.assistant.service;

import com.placement.assistant.model.QuestionDocument;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final DataIngestionService dataIngestionService;
    private final Map<String, Object> cachedDashboard = new ConcurrentHashMap<>();

    public AnalyticsService(DataIngestionService dataIngestionService) {
        this.dataIngestionService = dataIngestionService;
    }

    @PostConstruct
    public void computeAnalytics() {
        List<QuestionDocument> allQuestions = dataIngestionService.getQuestionDocuments();
        List<Map<String, Object>> companyRecords = dataIngestionService.getCompanyRecords();
        List<Map<String, Object>> expRecords = dataIngestionService.getExperienceRecords();

        Set<String> companiesSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Set<String> rolesSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Set<String> batchesSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Map<String, Long> categoryCounts = new HashMap<>();
        Map<String, Long> topicCounts = new HashMap<>();
        Map<String, Long> oaTopicCounts = new HashMap<>();
        Map<String, Long> companyQuestionCounts = new HashMap<>();
        Map<String, Set<String>> companyRolesMap = new HashMap<>();
        Map<String, Long> batchQuestionCounts = new HashMap<>();
        Map<String, Long> roleQuestionCounts = new HashMap<>();

        for (Map<String, Object> rec : companyRecords) {
            String comp = Optional.ofNullable((String) rec.get("company_name")).map(String::trim).orElse("");
            String role = Optional.ofNullable((String) rec.get("role_name")).map(String::trim).orElse("");
            String batch = Optional.ofNullable(rec.get("batch")).map(String::valueOf).map(String::trim).orElse("");

            if (!comp.isBlank()) {
                companiesSet.add(comp);
                companyRolesMap.computeIfAbsent(comp, k -> new HashSet<>());
                if (!role.isBlank()) {
                    companyRolesMap.get(comp).add(role);
                }
            }
            if (!role.isBlank()) rolesSet.add(role);
            if (!batch.isBlank()) batchesSet.add(batch);

            List<String> topics = (List<String>) rec.get("topics");
            if (topics != null) {
                for (String t : topics) {
                    if (t != null && !t.isBlank()) {
                        topicCounts.put(t.trim(), topicCounts.getOrDefault(t.trim(), 0L) + 1);
                    }
                }
            }

            List<String> oaTopics = (List<String>) rec.get("oa_topics");
            if (oaTopics != null) {
                for (String ot : oaTopics) {
                    if (ot != null && !ot.isBlank()) {
                        oaTopicCounts.put(ot.trim(), oaTopicCounts.getOrDefault(ot.trim(), 0L) + 1);
                    }
                }
            }
        }

        long totalQuestions = allQuestions.size();

        for (QuestionDocument q : allQuestions) {
            Map<String, Object> meta = q.metadata();
            String comp = (String) meta.getOrDefault("company_name", "");
            String role = (String) meta.getOrDefault("role_name", "");
            String batch = (String) meta.getOrDefault("batch", "");
            String cat = (String) meta.getOrDefault("category", "technical");

            if (!comp.isBlank()) companyQuestionCounts.put(comp, companyQuestionCounts.getOrDefault(comp, 0L) + 1);
            if (!role.isBlank()) roleQuestionCounts.put(role, roleQuestionCounts.getOrDefault(role, 0L) + 1);
            if (!batch.isBlank()) batchQuestionCounts.put(batch, batchQuestionCounts.getOrDefault(batch, 0L) + 1);
            if (!cat.isBlank()) categoryCounts.put(cat, categoryCounts.getOrDefault(cat, 0L) + 1);
        }

        // Experiences aggregation
        Map<String, Long> outcomeCounts = new HashMap<>();
        Map<String, Long> hiringModeCounts = new HashMap<>();
        List<Map<String, String>> sampleTips = new ArrayList<>();

        for (Map<String, Object> exp : expRecords) {
            String outcome = (String) exp.getOrDefault("outcome", "");
            String hm = (String) exp.getOrDefault("hiring_mode", "");
            String advice = (String) exp.getOrDefault("advice", "");

            if (outcome != null && !outcome.isBlank()) outcomeCounts.put(outcome, outcomeCounts.getOrDefault(outcome, 0L) + 1);
            if (hm != null && !hm.isBlank()) hiringModeCounts.put(hm, hiringModeCounts.getOrDefault(hm, 0L) + 1);
            if (advice != null && !advice.isBlank()) {
                sampleTips.add(Map.of(
                        "company_name", (String) exp.getOrDefault("company_name", ""),
                        "role_name", (String) exp.getOrDefault("role_name", ""),
                        "batch", String.valueOf(exp.getOrDefault("batch", "")),
                        "advice", advice.length() > 300 ? advice.substring(0, 300) + "..." : advice,
                        "outcome", outcome != null ? outcome : ""
                ));
            }
        }

        // Overview
        Map<String, Object> overview = Map.of(
                "total_questions", totalQuestions,
                "total_companies", companiesSet.size(),
                "total_roles", rolesSet.size(),
                "total_batches", batchesSet.size(),
                "total_experiences", expRecords.size(),
                "total_company_role_records", companyRecords.size()
        );

        // Topics sorted
        List<Map<String, Object>> sortedTopics = topicCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(30)
                .map(e -> Map.<String, Object>of("topic", e.getKey(), "count", e.getValue()))
                .collect(Collectors.toList());

        // Companies sorted
        List<Map<String, Object>> sortedCompanies = companyQuestionCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(30)
                .map(e -> {
                    String cName = e.getKey();
                    long qCount = e.getValue();
                    int rCount = companyRolesMap.getOrDefault(cName, Collections.emptySet()).size();
                    return Map.<String, Object>of(
                            "company_name", cName,
                            "question_count", qCount,
                            "role_count", rCount
                    );
                })
                .collect(Collectors.toList());

        // Categories sorted
        List<Map<String, Object>> sortedCategories = categoryCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> {
                    double pct = totalQuestions > 0 ? Math.round((double) e.getValue() / totalQuestions * 1000.0) / 10.0 : 0.0;
                    return Map.<String, Object>of(
                            "category", e.getKey(),
                            "count", e.getValue(),
                            "percentage", pct
                    );
                })
                .collect(Collectors.toList());

        // Batches sorted
        List<Map<String, Object>> sortedBatches = batchQuestionCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> Map.<String, Object>of("batch", e.getKey(), "question_count", e.getValue()))
                .collect(Collectors.toList());

        // Filter Options
        Map<String, Object> filterOptions = Map.of(
                "companies", new ArrayList<>(companiesSet),
                "roles", new ArrayList<>(rolesSet),
                "batches", new ArrayList<>(batchesSet),
                "categories", new ArrayList<>(categoryCounts.keySet())
        );

        cachedDashboard.put("overview", overview);
        cachedDashboard.put("topics", sortedTopics);
        cachedDashboard.put("oa_topics", Collections.emptyList());
        cachedDashboard.put("companies", sortedCompanies);
        cachedDashboard.put("categories", sortedCategories);
        cachedDashboard.put("batches", sortedBatches);
        cachedDashboard.put("roles", Collections.emptyList());
        cachedDashboard.put("experiences", Map.of(
                "total", expRecords.size(),
                "outcomes", outcomeCounts,
                "hiring_modes", hiringModeCounts,
                "sample_tips", sampleTips.stream().limit(8).collect(Collectors.toList())
        ));
        cachedDashboard.put("filter_options", filterOptions);
    }

    public Map<String, Object> getDashboard() {
        if (cachedDashboard.isEmpty()) {
            computeAnalytics();
        }
        return cachedDashboard;
    }

    public Map<String, Object> getOverview() {
        return (Map<String, Object>) getDashboard().getOrDefault("overview", Collections.emptyMap());
    }

    public Map<String, Object> getFilterOptions() {
        return (Map<String, Object>) getDashboard().getOrDefault("filter_options", Collections.emptyMap());
    }
}
