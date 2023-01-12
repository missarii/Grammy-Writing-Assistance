package com.grammy.service;

import com.grammy.model.Document;
import com.grammy.repository.DocumentRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SimilarityService {

    private final DocumentRepository documentRepository;

    public SimilarityService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public Map<String, Object> checkInternalSimilarity(UUID currentDocId, String text) {
        if (text == null || text.isBlank()) {
            return Map.of("similarityScore", 0.0, "matchedDocument", "None", "status", "Clear");
        }

        List<Document> otherDocs = documentRepository.findAll().stream()
                .filter(d -> !d.getId().equals(currentDocId))
                .toList();

        if (otherDocs.isEmpty()) {
            return Map.of("similarityScore", 0.0, "matchedDocument", "None", "status", "No external corpus found");
        }

        double maxScore = 0.0;
        String matchedTitle = "None";

        // Jaccard similarity across sentence n-grams
        Set<String> inputTokens = extractNgrams(text);

        for (Document doc : otherDocs) {
            Set<String> docTokens = extractNgrams(doc.getContent());
            double score = calculateJaccardSimilarity(inputTokens, docTokens);
            if (score > maxScore) {
                maxScore = score;
                matchedTitle = doc.getTitle();
            }
        }

        double finalScorePercent = Math.round(maxScore * 1000.0) / 10.0;

        return Map.of(
                "similarityScore", finalScorePercent,
                "matchedDocument", matchedTitle,
                "status", finalScorePercent > 75.0 ? "High Similarity Detected" : "Original Writing"
        );
    }

    private Set<String> extractNgrams(String text) {
        if (text == null) return Collections.emptySet();
        String[] words = text.toLowerCase().replaceAll("[^a-z0-9 ]", "").split("\\s+");
        Set<String> ngrams = new HashSet<>();
        for (int i = 0; i < words.length - 1; i++) {
            ngrams.add(words[i] + "_" + words[i + 1]);
        }
        return ngrams;
    }

    private double calculateJaccardSimilarity(Set<String> s1, Set<String> s2) {
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;
        Set<String> intersection = new HashSet<>(s1);
        intersection.retainAll(s2);
        Set<String> union = new HashSet<>(s1);
        union.addAll(s2);
        return (double) intersection.size() / union.size();
    }
}
