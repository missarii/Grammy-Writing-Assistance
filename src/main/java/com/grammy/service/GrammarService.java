package com.grammy.service;

import com.grammy.dto.SuggestionDto;
import com.grammy.model.UserDictionaryEntry;
import com.grammy.repository.UserDictionaryRepository;
import org.languagetool.JLanguageTool;
import org.languagetool.language.AmericanEnglish;
import org.languagetool.rules.RuleMatch;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GrammarService {

    private final JLanguageTool languageTool;
    private final UserDictionaryRepository dictionaryRepository;

    public GrammarService(UserDictionaryRepository dictionaryRepository) {
        this.languageTool = new JLanguageTool(new AmericanEnglish());
        this.dictionaryRepository = dictionaryRepository;
    }

    public List<SuggestionDto> checkText(UUID userId, String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }

        Set<String> userWords = dictionaryRepository.findByUserId(userId).stream()
                .map(e -> e.getWord().toLowerCase())
                .collect(Collectors.toSet());

        try {
            List<RuleMatch> matches = languageTool.check(text);
            List<SuggestionDto> suggestions = new ArrayList<>();

            for (RuleMatch match : matches) {
                String original = text.substring(match.getFromPos(), match.getToPos());
                if (userWords.contains(original.trim().toLowerCase())) {
                    continue; // Skip whitelisted words in user dictionary
                }

                String replacement = match.getSuggestedReplacements().isEmpty() ? "" : match.getSuggestedReplacements().get(0);
                String type = match.getRule().getCategory().getName().toUpperCase();
                if (type.contains("SPELL")) type = "SPELLING";
                else if (type.contains("GRAMMAR")) type = "GRAMMAR";
                else if (type.contains("PUNCTUATION")) type = "PUNCTUATION";
                else type = "STYLE";

                suggestions.add(new SuggestionDto(
                        UUID.randomUUID(),
                        type,
                        original,
                        replacement,
                        match.getFromPos(),
                        match.getToPos(),
                        0.95,
                        match.getMessage()
                ));
            }

            return suggestions;
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }
}
