package com.placement.assistant.service;

import com.placement.assistant.model.PaginatedResponse;
import com.placement.assistant.model.QuestionDocument;
import jakarta.annotation.PostConstruct;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.ByteBuffersDirectory;
import org.apache.lucene.store.Directory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RetrievalService {

    private static final Logger logger = LoggerFactory.getLogger(RetrievalService.class);

    private final DataIngestionService dataIngestionService;
    private final StandardAnalyzer analyzer = new StandardAnalyzer();
    private Directory luceneDirectory;
    private DirectoryReader directoryReader;
    private IndexSearcher indexSearcher;

    public RetrievalService(DataIngestionService dataIngestionService) {
        this.dataIngestionService = dataIngestionService;
    }

    @PostConstruct
    public void buildIndex() {
        try {
            luceneDirectory = new ByteBuffersDirectory();
            IndexWriterConfig config = new IndexWriterConfig(analyzer);
            try (IndexWriter writer = new IndexWriter(luceneDirectory, config)) {
                for (QuestionDocument q : dataIngestionService.getQuestionDocuments()) {
                    Document doc = new Document();
                    doc.add(new StringField("id", q.id(), Field.Store.YES));
                    doc.add(new TextField("text", q.text(), Field.Store.YES));

                    Map<String, Object> meta = q.metadata();
                    String comp = (String) meta.getOrDefault("company_name", "");
                    String role = (String) meta.getOrDefault("role_name", "");
                    String batch = (String) meta.getOrDefault("batch", "");
                    String cat = (String) meta.getOrDefault("category", "");

                    doc.add(new StringField("company_name", comp.toLowerCase(), Field.Store.YES));
                    doc.add(new StringField("role_name", role.toLowerCase(), Field.Store.YES));
                    doc.add(new StringField("batch", batch.toLowerCase(), Field.Store.YES));
                    doc.add(new StringField("category", cat.toLowerCase(), Field.Store.YES));

                    writer.addDocument(doc);
                }
            }

            directoryReader = DirectoryReader.open(luceneDirectory);
            indexSearcher = new IndexSearcher(directoryReader);
            logger.info("Successfully built Lucene in-memory index for {} placement questions.", dataIngestionService.getQuestionDocuments().size());
        } catch (IOException e) {
            logger.error("Failed to build Lucene index: {}", e.getMessage(), e);
        }
    }

    public List<QuestionDocument> retrieveSemantic(
            String userQuery,
            int topK,
            String companyName,
            String roleName,
            String batch,
            String category
    ) {
        if (userQuery == null || userQuery.isBlank()) {
            return Collections.emptyList();
        }

        List<QuestionDocument> results = new ArrayList<>();
        try {
            String escapedQuery = QueryParser.escape(userQuery.trim());
            if (escapedQuery.isBlank()) {
                return Collections.emptyList();
            }

            QueryParser parser = new QueryParser("text", analyzer);
            Query query = parser.parse(escapedQuery);

            TopDocs topDocs = indexSearcher.search(query, Math.max(topK * 4, 40));
            float maxScore = topDocs.scoreDocs.length > 0 ? topDocs.scoreDocs[0].score : 1.0f;

            for (ScoreDoc sd : topDocs.scoreDocs) {
                Document d = indexSearcher.doc(sd.doc);
                String id = d.get("id");
                Optional<QuestionDocument> opt = dataIngestionService.getQuestionById(id);
                if (opt.isPresent()) {
                    QuestionDocument q = opt.get();

                    // Apply filters if present
                    if (companyName != null && !companyName.isBlank()) {
                        String c = (String) q.metadata().getOrDefault("company_name", "");
                        if (!c.equalsIgnoreCase(companyName.trim())) continue;
                    }
                    if (roleName != null && !roleName.isBlank()) {
                        String r = (String) q.metadata().getOrDefault("role_name", "");
                        if (!r.equalsIgnoreCase(roleName.trim())) continue;
                    }
                    if (batch != null && !batch.isBlank()) {
                        String b = (String) q.metadata().getOrDefault("batch", "");
                        if (!b.equalsIgnoreCase(batch.trim())) continue;
                    }
                    if (category != null && !category.isBlank()) {
                        String cat = (String) q.metadata().getOrDefault("category", "");
                        if (!cat.equalsIgnoreCase(category.trim())) continue;
                    }

                    double normalizedScore = Math.min(1.0, Math.round((sd.score / maxScore) * 100.0) / 100.0);
                    results.add(new QuestionDocument(q.id(), q.text(), q.metadata(), normalizedScore, "semantic"));
                    if (results.size() >= topK) {
                        break;
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Lucene search error, falling back to stream search: {}", e.getMessage());
        }

        // Fallback or complement with stream filter if Lucene returned empty (e.g. special characters or exact terms)
        if (results.isEmpty()) {
            results = searchComprehensive(userQuery, companyName, roleName, batch, category, 1, topK).items();
        }

        return results;
    }

    public PaginatedResponse searchComprehensive(
            String keyword,
            String companyName,
            String roleName,
            String batch,
            String category,
            int page,
            int pageSize
    ) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim().toLowerCase() : null;
        String cleanCompany = (companyName != null && !companyName.isBlank()) ? companyName.trim().toLowerCase() : null;
        String cleanRole = (roleName != null && !roleName.isBlank()) ? roleName.trim().toLowerCase() : null;
        String cleanBatch = (batch != null && !batch.isBlank()) ? batch.trim().toLowerCase() : null;
        String cleanCategory = (category != null && !category.isBlank()) ? category.trim().toLowerCase() : null;

        List<QuestionDocument> filtered = dataIngestionService.getQuestionDocuments().stream()
                .filter(q -> {
                    Map<String, Object> meta = q.metadata();

                    if (cleanCompany != null) {
                        String c = ((String) meta.getOrDefault("company_name", "")).toLowerCase();
                        if (!c.contains(cleanCompany)) return false;
                    }
                    if (cleanRole != null) {
                        String r = ((String) meta.getOrDefault("role_name", "")).toLowerCase();
                        if (!r.contains(cleanRole)) return false;
                    }
                    if (cleanBatch != null) {
                        String b = ((String) meta.getOrDefault("batch", "")).toLowerCase();
                        if (!b.equals(cleanBatch)) return false;
                    }
                    if (cleanCategory != null) {
                        String cat = ((String) meta.getOrDefault("category", "")).toLowerCase();
                        if (!cat.equals(cleanCategory)) return false;
                    }
                    if (cleanKeyword != null) {
                        String text = q.text().toLowerCase();
                        if (!text.contains(cleanKeyword)) return false;
                    }
                    return true;
                })
                .sorted(Comparator
                        .comparing((QuestionDocument q) -> ((String) q.metadata().getOrDefault("company_name", "")).toLowerCase())
                        .thenComparing(q -> ((String) q.metadata().getOrDefault("role_name", "")).toLowerCase())
                        .thenComparing(QuestionDocument::id)
                )
                .collect(Collectors.toList());

        int total = filtered.size();
        int safePage = Math.max(1, page);
        int safePageSize = Math.max(1, pageSize);
        int totalPages = total > 0 ? (int) Math.ceil((double) total / safePageSize) : 1;

        int fromIndex = (safePage - 1) * safePageSize;
        int toIndex = Math.min(fromIndex + safePageSize, total);

        List<QuestionDocument> items = (fromIndex < total) ? filtered.subList(fromIndex, toIndex) : Collections.emptyList();

        return new PaginatedResponse(
                items,
                total,
                safePage,
                safePageSize,
                totalPages,
                toIndex < total,
                safePage > 1
        );
    }
}
