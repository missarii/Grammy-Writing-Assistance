# Feature 05 — Paraphrasing Engine

## 1. Overview
The **Paraphrasing Engine** provides contextual sentence and paragraph restructuring while preserving fundamental semantic meaning. Users can adjust two precise sliders: **Creativity** (low to high divergence) and **Length** (shorten, match, or expand), alongside style selection.

---

## 2. Paraphrasing Controls & Parameters

```text
Creativity (Temperature Scaling):
Low (0.2) ───────────● (0.7) ────── High (1.0)

Length Option:
[ SHORT | SAME | LONGER ]

Style Option:
[ ACADEMIC | PROFESSIONAL | SIMPLE | TECHNICAL ]
```

---

## 3. Data Transformation Example

### Original Input
> "Cloud computing allows organizations to access computing resources over the internet."

### Paraphrased Output (Professional, Creativity: Medium, Length: Same)
> "Cloud computing enables organizations to obtain computational resources through internet-based services."

---

## 4. API Specification & Code Implementation

### Endpoint
`POST /api/ai/paraphrase`

### Request Schema
```json
{
  "text": "Cloud computing allows organizations to access computing resources over the internet.",
  "creativity": 0.7,
  "lengthOption": "SAME",
  "style": "PROFESSIONAL"
}
```

### Response Schema
```json
{
  "original": "Cloud computing allows organizations to access computing resources over the internet.",
  "paraphrased": "Cloud computing enables organizations to obtain computational resources through internet-based services.",
  "creativity": 0.7,
  "lengthOption": "SAME",
  "style": "PROFESSIONAL",
  "executionTimeMs": 410
}
```

### Java Paraphrase Service Snippet
```java
@Service
public class ParaphraseService {

    private final LocalAiProvider aiProvider;

    public ParaphraseService(LocalAiProvider aiProvider) {
        this.aiProvider = aiProvider;
    }

    public ParaphraseResponse paraphrase(ParaphraseRequest req) {
        String lengthInstruction = switch (req.lengthOption()) {
            case "SHORT" -> "Make the paraphrased output significantly more concise.";
            case "LONGER" -> "Elaborate slightly and expand on details while maintaining core truth.";
            default -> "Keep the word count and structure roughly equivalent to original.";
        };

        String prompt = String.format(
            "Paraphrase the following text in a %s style. %s Creativity setting is %.1f. Return ONLY the paraphrased text:\n\"%s\"",
            req.style(), lengthInstruction, req.creativity(), req.text()
        );

        String result = aiProvider.generate(prompt, req.creativity());
        return new ParaphraseResponse(req.text(), result.trim(), req.creativity(), req.lengthOption(), req.style());
    }
}
```
