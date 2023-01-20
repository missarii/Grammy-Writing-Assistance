package com.grammy.controller;

import com.grammy.dto.AnalysisResponseDto;
import com.grammy.service.AnalysisOrchestratorService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;
import java.util.UUID;

@Controller
public class WebSocketAnalysisController {

    private final AnalysisOrchestratorService orchestratorService;
    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketAnalysisController(AnalysisOrchestratorService orchestratorService,
                                        SimpMessagingTemplate messagingTemplate) {
        this.orchestratorService = orchestratorService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/analyze")
    public void processDocumentChange(Map<String, String> payload) {
        String docIdStr = payload.get("documentId");
        String content = payload.get("content");
        UUID docId = docIdStr != null ? UUID.fromString(docIdStr) : UUID.randomUUID();
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000001"); // Default user session

        AnalysisResponseDto response = orchestratorService.analyze(docId, userId, content);
        messagingTemplate.convertAndSend("/topic/suggestions/" + docIdStr, response);
    }
}
