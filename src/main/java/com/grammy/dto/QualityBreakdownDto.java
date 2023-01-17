package com.grammy.dto;

public record QualityBreakdownDto(
    int overallScore,
    int grammarScore,
    int clarityScore,
    int readabilityScore,
    int vocabularyScore,
    int consistencyScore,
    int structureScore
) {}
