package com.grammy.service;

import com.grammy.dto.AnalysisResponseDto;
import com.grammy.dto.QualityBreakdownDto;
import com.grammy.dto.SuggestionDto;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AnalysisOrchestratorService {

    private final GrammarService grammarService;
    private final QualityCalculatorService qualityCalculatorService;
    private final LocalAiService aiService;

    public AnalysisOrchestratorService(GrammarService grammarService,
                                       QualityCalculatorService qualityCalculatorService,
                                       LocalAiService aiService) {
        this.grammarService = grammarService;
        this.qualityCalculatorService = qualityCalculatorService;
        this.aiService = aiService;
    }

    public AnalysisResponseDto analyze(UUID documentId, UUID userId, String content) {
        long startTime = System.currentTimeMillis();

        // 1. Run deterministic grammar check
        List<SuggestionDto> suggestions = grammarService.checkText(userId, content);

        // 2. Compute writing quality score breakdown
        QualityBreakdownDto quality = qualityCalculatorService.calculateQuality(content, suggestions.size());

        // 3. Analyze tone
        Map<String, Object> toneMap = aiService.analyzeTone(content);
        String primaryTone = (String) toneMap.getOrDefault("primaryTone", "Neutral");
        String secondaryTone = (String) toneMap.getOrDefault("secondaryTone", "None");
        @SuppressWarnings("unchecked")
        Map<String, Double> toneScores = (Map<String, Double>) toneMap.getOrDefault("scores", Collections.emptyMap());

        long executionTime = System.currentTimeMillis() - startTime;

        return new AnalysisResponseDto(
                documentId, suggestions, quality, primaryTone, secondaryTone, toneScores, executionTime
        );
    }
}
