# Feature 02 — Sentence Rewriting Engine

## 1. Overview
The **Sentence Rewriting Engine** leverages the local AI model server (via Spring AI) to rewrite user-selected sentences or paragraphs according to specific stylistic targets: Clear, Concise, Professional, Technical, Academic, or Friendly.

---

## 2. Supported Modes

* **Clear**: Eliminates jargon and simplifies complex sentence structures.
* **Concise**: Trims unnecessary wordiness while preserving exact semantic meaning.
* **Professional**: Enhances tone for corporate communication and executive correspondence.
* **Technical**: Emphasizes precision, domain terminology, and structured clarity.
* **Academic**: Uses formal scholarly register, passive voice where appropriate, and objective vocabulary.
* **Friendly**: Warm, approachable, conversational tone for informal outreach.

---

## 3. Sequence Diagram

```text
 Client (Browser)             REST Controller               AI Gateway Service           Local AI Model Server
        │                           │                                │                             │
        │── POST /api/ai/rewrite ──►│                                │                             │
        │   { text, style }         │── rewrite(text, style) ───────►│                             │
        │                           │                                │── Build Prompt (System+User)│
        │                           │                                │── POST /v1/chat/completions►│
        │                           │                                │◄─ JSON Response ────────────│
        │                           │◄─ RewriteResponse ─────────────│                             │
        │◄─ HTTP 200 OK ────────────│                                │                             │
```

---

## 4. API Specification & Code Snippets

### Endpoint
`POST /api/ai/rewrite`

### Request Body
```json
{
  "text": "The system is not working properly because there are many problems.",
  "style": "PROFESSIONAL"
}
```

### Response Body
```json
{
  "original": "The system is not working properly because of many problems.",
  "result": "The system's functionality has been compromised due to numerous issues.",
  "style": "PROFESSIONAL"
}
```

### Java Controller & Spring AI Service
```java
@RestController
@RequestMapping("/api/ai")
public class SentenceRewriteController {

    private final LocalAiProvider aiProvider;

    public SentenceRewriteController(LocalAiProvider aiProvider) {
        this.aiProvider = aiProvider;
    }

    @PostMapping("/rewrite")
    public ResponseEntity<RewriteResponse> rewrite(@Valid @RequestBody RewriteRequest request) {
        String prompt = String.format(
            "Rewrite the following text in a %s style. Preserve original meaning, return ONLY the rewritten text:\n\"%s\"",
            request.style(), request.text()
        );

        String result = aiProvider.generate(prompt);
        return ResponseEntity.ok(new RewriteResponse(request.text(), result.trim(), request.style()));
    }
}
```
