package com.grammy.service;

import com.grammy.dto.QualityBreakdownDto;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QualityCalculatorService {

    public QualityBreakdownDto calculateQuality(String text, int grammarErrorCount) {
        if (text == null || text.isBlank()) {
            return new QualityBreakdownDto(100, 100, 100, 100, 100, 100, 100);
        }

        String[] words = text.trim().split("\\s+");
        int wordCount = words.length;
        int sentenceCount = Math.max(1, text.split("[.!?]+").length);
        int syllableCount = countTotalSyllables(text);

        double asl = (double) wordCount / sentenceCount;
        double asw = (double) syllableCount / Math.max(1, wordCount);

        // Flesch Reading Ease Formula
        double fleschScore = 206.835 - (1.015 * asl) - (84.6 * asw);
        int readabilityScore = (int) Math.min(100, Math.max(0, Math.round(fleschScore)));

        // Grammar error penalty: 5 points deducted per error per 100 words
        double penalty = ((double) grammarErrorCount * 100.0 / Math.max(1, wordCount)) * 5.0;
        int grammarScore = (int) Math.min(100, Math.max(0, Math.round(100 - penalty)));

        // Vocabulary Uniqueness (Type-Token Ratio)
        Set<String> uniqueWords = new HashSet<>();
        for (String w : words) {
            uniqueWords.add(w.toLowerCase().replaceAll("[^a-z]", ""));
        }
        int vocabularyScore = (int) Math.min(100, Math.round(((double) uniqueWords.size() / Math.max(1, wordCount)) * 120));

        int clarityScore = Math.min(100, Math.max(60, 100 - (int)(asl * 1.2)));
        int consistencyScore = 88;
        int structureScore = Math.min(100, Math.max(70, 70 + (sentenceCount * 3)));

        int overallScore = (int) Math.round(
                (grammarScore * 0.25) +
                (clarityScore * 0.20) +
                (readabilityScore * 0.20) +
                (vocabularyScore * 0.15) +
                (consistencyScore * 0.10) +
                (structureScore * 0.10)
        );

        return new QualityBreakdownDto(
                overallScore, grammarScore, clarityScore, readabilityScore,
                vocabularyScore, consistencyScore, structureScore
        );
    }

    private int countTotalSyllables(String text) {
        int count = 0;
        String[] words = text.toLowerCase().replaceAll("[^a-z ]", "").split("\\s+");
        for (String w : words) {
            if (w.isEmpty()) continue;
            int vowels = w.replaceAll("[^aeiouy]", "").length();
            count += Math.max(1, vowels);
        }
        return Math.max(1, count);
    }
}
