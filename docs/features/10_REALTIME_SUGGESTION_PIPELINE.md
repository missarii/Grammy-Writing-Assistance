# Feature 10 — Real-Time Suggestion Pipeline

## 1. Overview
The **Real-Time Suggestion Pipeline** is the core interactive engine of Grammy. Rather than requiring manual batch requests, Grammy streams document changes over standard **Spring WebSocket (STOMP framing)** with client-side debouncing (~300–500ms), triggering incremental analysis and returning inline suggestions instantly.

---

## 2. End-to-End WebSocket Sequence Diagram

```text
 Client (Browser JS)           WebSocket Broker          Analysis Controller        Virtual Thread Executor        Local AI / NLP Engines
        │                              │                          │                            │                             │
        │── Typing Event (Keystroke) ──►│                          │                            │                             │
        │── Debounce Timer (400ms) ────►│                          │                            │                             │
        │                              │                          │                            │                             │
        │── STOMP SEND /app/analyze ──►│                          │                            │                             │
        │   { docId, content }         │── handleDocumentChange ─►│                            │                             │
        │                              │                          │── submitAsync(Tasks) ─────►│                             │
        │                              │                          │                            │── Run Grammar Check ───────►│
        │                              │                          │                            │── Run Tone Analysis ───────►│
        │                              │                          │                            │◄─ Combined Results ─────────│
        │                              │◄─ AnalysisCompletedEvent │                            │                             │
        │◄─ STOMP /topic/suggestions ──│                          │                            │                             │
        │   { suggestions: [...] }     │                          │                            │                             │
        │                              │                          │                            │                             │
        │── Highlight UI (Red/Blue) ───►│                          │                            │                             │
```

---

## 3. WebSocket Configuration & STOMP Handler

### Spring WebSocket Configuration (`WebSocketConfig.java`)
```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/grammy-ws")
            .setAllowedOriginPatterns("*")
            .withSockJS();
    }
}
```

### WebSocket Controller (`AnalysisWebSocketController.java`)
```java
@Controller
public class AnalysisWebSocketController {

    private final WritingAnalysisOrchestrator orchestrator;

    public AnalysisWebSocketController(WritingAnalysisOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @MessageMapping("/analyze")
    @SendTo("/topic/suggestions/{documentId}")
    public AnalysisResponse handleDocumentChange(DocumentChangeEvent event) {
        // Asynchronous virtual thread orchestration
        return orchestrator.analyze(event.userId(), event.documentId(), event.content());
    }
}
```

---

## 4. Frontend Client JS Debouncing (`app.js`)

```javascript
let socket = new SockJS('/grammy-ws');
let stompClient = Stomp.over(socket);
let debounceTimer = null;

stompClient.connect({}, function (frame) {
    console.log('Connected to Grammy WS: ' + frame);
    
    stompClient.subscribe('/topic/suggestions/' + documentId, function (response) {
        let analysis = JSON.parse(response.body);
        renderSuggestions(analysis.suggestions);
        updateScoreCards(analysis.qualityBreakdown);
    });
});

// Client-side 400ms Debouncing
document.getElementById('editor').addEventListener('input', function (e) {
    clearTimeout(debounceTimer);
    debounceTimer = setTimeout(() => {
        let content = e.target.value;
        stompClient.send("/app/analyze", {}, JSON.stringify({
            documentId: documentId,
            content: content
        }));
    }, 400);
});
```
