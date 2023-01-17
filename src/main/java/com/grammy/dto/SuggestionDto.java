package com.grammy.dto;

import java.util.UUID;

public record SuggestionDto(
    UUID id,
    String type,          // GRAMMAR, SPELLING, PUNCTUATION, TENSE
    String originalText,
    String replacementText,
    int startPosition,
    int endPosition,
    double confidence,
    String message
) {}
