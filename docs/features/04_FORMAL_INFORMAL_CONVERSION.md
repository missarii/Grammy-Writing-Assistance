# Feature 04 — Formal / Informal Conversion Engine

## 1. Overview
The **Formal / Informal Conversion Engine** enables bidirectional register adjustment, allowing users to rapidly convert informal draft notes into executive corporate correspondence, or turn complex technical/formal prose into friendly, accessible dialogue.

---

## 2. Supported Register Conversions
* **Informal ➔ Formal**: Expands contractions, adds polite framing, replaces slang with formal vocabulary.
* **Formal ➔ Informal**: Simplifies phrasing, uses natural contractions, adopts casual sentence flow.
* **Casual ➔ Professional**: Standardizes business terminology and objective tone.
* **Professional ➔ Friendly**: Adds warm greetings, approachable phrasing, and conversational markers.

---

## 3. Sequence Diagram

```text
 Client (Browser)             REST API Controller           Local AI Provider           Local Model Server
        │                              │                            │                            │
        │── POST /api/ai/convert ─────►│                            │                            │
        │   { text, targetRegister }   │── convert(text, register) ►│                            │
        │                              │                            │── Build Prompt Instructions│
        │                              │                            │── POST /v1/chat/completions►│
        │                              │                            │◄─ Converted Text Response ─│
        │                              │◄─ ConvertResponse ─────────│                            │
        │◄─ HTTP 200 OK ───────────────│                            │                            │
```

---

## 4. Example Transformation Data

### Informal Input
> "Hey, I need this done ASAP. Can you check it?"

### Formal Output
> "I would appreciate it if this task could be completed as soon as possible. Could you please review the attached document at your earliest convenience?"

---

## 5. API Definition & Code Snippet

### Endpoint
`POST /api/ai/convert-register`

### Request Schema
```json
{
  "text": "Hey, I need this done ASAP. Can you check it?",
  "sourceRegister": "INFORMAL",
  "targetRegister": "FORMAL"
}
```

### Java Register Converter Component
```java
@Component
public class RegisterConversionEngine {

    private final LocalAiProvider aiProvider;

    public RegisterConversionEngine(LocalAiProvider aiProvider) {
        this.aiProvider = aiProvider;
    }

    public String convertRegister(String text, String targetRegister) {
        String systemInstruction = switch (targetRegister.toUpperCase()) {
            case "FORMAL" -> "Convert informal/casual text into professional, polite, formal business correspondence.";
            case "INFORMAL" -> "Convert formal text into natural, relaxed, conversational informal language.";
            case "FRIENDLY" -> "Convert technical or distant prose into warm, welcoming, friendly dialogue.";
            default -> "Rewrite text maintaining clarity while applying target register: " + targetRegister;
        };

        String prompt = String.format("%s\n\nOriginal Text:\n\"%s\"\n\nConverted Output:", systemInstruction, text);
        return aiProvider.generate(prompt).trim();
    }
}
```
