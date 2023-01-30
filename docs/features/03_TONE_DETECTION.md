# Feature 03 — Tone Detection Engine

## 1. Overview
The **Tone Detection Engine** evaluates document text to identify primary and secondary emotional and stylistic tones (e.g., Professional, Urgent, Informal, Confident, Persuasive, Academic, Technical). It allows authors to ensure their written communication matches their intended audience.

---

## 2. Detected Tone Categories
* **Professional** / **Formal**
* **Informal** / **Casual**
* **Urgent** / **Direct**
* **Friendly** / **Warm**
* **Confident** / **Assertive**
* **Academic** / **Technical**
* **Persuasive** / **Analytical**

---

## 3. Architecture & API Specification

### Endpoint
`POST /api/ai/tone`

### Request Payload
```json
{
  "text": "Hey, can you fix this ASAP? We need to deploy before EOD."
}
```

### Response Payload
```json
{
  "primaryTone": "Informal",
  "secondaryTone": "Urgent",
  "confidenceScores": {
    "Informal": 0.92,
    "Urgent": 0.88,
    "Professional": 0.15
  },
  "suggestions": "Consider using formal framing if contacting external stakeholders."
}
```

---

## 4. Java Implementation

```java
@Service
public class ToneAnalysisService {

    private final LocalAiProvider aiProvider;
    private final ObjectMapper objectMapper;

    public ToneAnalysisService(LocalAiProvider aiProvider, ObjectMapper objectMapper) {
        this.aiProvider = aiProvider;
        this.objectMapper = objectMapper;
    }

    public ToneAnalysisResult analyzeTone(String text) {
        String prompt = """
            Analyze the tone of the following text. Return valid JSON only with fields:
            "primaryTone", "secondaryTone", "confidenceScores" (map of tone to float 0-1).
            Text: "%s"
            """.formatted(text);

        String jsonOutput = aiProvider.generate(prompt);
        try {
            return objectMapper.readValue(jsonOutput, ToneAnalysisResult.class);
        } catch (JsonProcessingException e) {
            return new ToneAnalysisResult("Neutral", "None", Map.of("Neutral", 1.0));
        }
    }
}
```
