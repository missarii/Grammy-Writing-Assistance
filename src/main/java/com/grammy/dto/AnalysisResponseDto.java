package com.grammy.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record AnalysisResponseDto(
    UUID documentId,
    List<SuggestionDto> suggestions,
    QualityBreakdownDto quality,
    String primaryTone,
    String secondaryTone,
    Map<String, Double> toneScores,
    long executionTimeMs
) {}
