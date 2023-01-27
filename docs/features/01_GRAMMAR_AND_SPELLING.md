# Feature 01 — Grammar & Spelling Correction Engine

## 1. Overview
The **Grammar & Spelling Correction Engine** provides fast, deterministic detection of grammatical errors, spelling mistakes, punctuation anomalies, subject-verb disagreements, incorrect tenses, and duplicated words. It integrates directly with the user's custom dictionary to suppress false positives.

---

## 2. Sequence Diagram

```text
 Client (Browser)           WebSocket Handler          Grammar Service         User Dictionary Cache        LanguageTool Engine
        │                           │                         │                          │                          │
        │── DOCUMENT_CHANGED ──────►│                         │                          │                          │
        │                           │── analyze(text, userId)►│                          │                          │
        │                           │                         │── getDictionary(userId)─►│                          │
        │                           │                         │◄─ HashSet<String> ───────│                          │
        │                           │                         │                                                     │
        │                           │                         │── checkRules(text) ────────────────────────────────►│
        │                           │                         │◄─ List<RuleMatch> ──────────────────────────────────│
        │                           │                         │                                                     │
        │                           │                         │── Filter out Whitelisted Words                      │
        │                           │                         │── Build Structured Suggestions                      │
        │                           │◄─ AnalysisResponse ─────│                                                     │
        │◄─ SUGGESTIONS_PAYLOAD ────│                         │                                                     │
```

---

## 3. Structured Data Model

### Suggestion JSON Payload
```json
{
  "documentId": "doc-89412",
  "suggestions": [
    {
      "id": "sug-101",
      "type": "GRAMMAR",
      "original": "She have completed",
      "replacement": "She completed",
      "start": 0,
      "end": 18,
      "confidence": 0.96,
      "message": "Subject-verb agreement error. 'She' requires a singular verb form.",
      "ruleId": "SUBJECT_VERB_AGREEMENT"
    }
  ]
}
```

---

## 4. Technical Implementation Details

### Java Rule Checking Service (`GrammarService.java`)
```java
@Service
public class GrammarService {

    private final JLanguageTool languageTool;
    private final UserDictionaryService dictionaryService;

    public GrammarService(UserDictionaryService dictionaryService) {
        this.languageTool = new JLanguageTool(new AmericanEnglish());
        this.dictionaryService = dictionaryService;
    }

    public List<SuggestionDto> checkText(UUID userId, String text) throws IOException {
        Set<String> userDict = dictionaryService.getUserWords(userId);
        List<RuleMatch> matches = languageTool.check(text);
        
        return matches.stream()
            .filter(match -> !isWhitelisted(match, text, userDict))
            .map(match -> new SuggestionDto(
                UUID.randomUUID(),
                mapType(match),
                text.substring(match.getFromPos(), match.getToPos()),
                match.getSuggestedReplacements().isEmpty() ? "" : match.getSuggestedReplacements().get(0),
                match.getFromPos(),
                match.getToPos(),
                0.95,
                match.getMessage()
            ))
            .collect(Collectors.toList());
    }

    private boolean isWhitelisted(RuleMatch match, String text, Set<String> userDict) {
        String token = text.substring(match.getFromPos(), match.getToPos()).trim().toLowerCase();
        return userDict.contains(token);
    }
}
```
