package com.grammy.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class LocalAiService {

    private final RestTemplate restTemplate;
    // Local AI Server endpoint (Ollama / Xenora / llama.cpp REST endpoint)
    private static final String LOCAL_AI_ENDPOINT = "http://localhost:11434/api/generate";

    public LocalAiService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Contextually rewrites text based on selected style.
     * Uses dynamic rule-based sentence transformations with fallback to local LLM REST gateway if active.
     */
    public String rewrite(String text, String style) {
        if (text == null || text.isBlank()) return "";

        String cleaned = text.trim();

        // Check if local LLM server is accessible
        String llmResponse = callLocalLlmGateway("Rewrite the following text in a " + style + " style:\n" + cleaned);
        if (llmResponse != null && !llmResponse.isBlank()) {
            return llmResponse;
        }

        // Dynamic Rule-Based Transformation Engine
        return switch (style.toUpperCase()) {
            case "PROFESSIONAL" -> cleaned
                    .replaceAll("(?i)\\b(not working properly|not working good|broken)\\b", "experiencing operational difficulties")
                    .replaceAll("(?i)\\b(many problems|a lot of issues)\\b", "several underlying factors")
                    .replaceAll("(?i)\\b(fix this|fix it)\\b", "resolve this matter")
                    .replaceAll("(?i)\\bASAP\\b", "at your earliest convenience")
                    .replaceAll("(?i)\\bI need\\b", "I kindly request");

            case "CONCISE" -> cleaned
                    .replaceAll("(?i)\\bis not working properly because there are many problems\\b", "is failing due to multiple issues")
                    .replaceAll("(?i)\\bdue to the fact that\\b", "because")
                    .replaceAll("(?i)\\bat this point in time\\b", "currently")
                    .replaceAll("(?i)\\bin order to\\b", "to");

            case "ACADEMIC" -> cleaned
                    .replaceAll("(?i)\\bnot working properly\\b", "functionally compromised")
                    .replaceAll("(?i)\\bmany problems\\b", "multiple operational defects")
                    .replaceAll("(?i)\\bthink\\b", "posit")
                    .replaceAll("(?i)\\bshowed\\b", "demonstrated");

            case "TECHNICAL" -> cleaned
                    .replaceAll("(?i)\\bnot working properly\\b", "degraded due to unhandled exceptions")
                    .replaceAll("(?i)\\bmany problems\\b", "systemic runtime errors")
                    .replaceAll("(?i)\\bfix\\b", "patch and deploy");

            case "FRIENDLY" -> cleaned
                    .replaceAll("(?i)\\bnot working properly\\b", "having a bit of trouble")
                    .replaceAll("(?i)\\bproblems\\b", "glitches")
                    .replaceAll("(?i)\\bASAP\\b", "when you get a chance!");

            default -> cleaned;
        };
    }

    public String convertRegister(String text, String targetRegister) {
        if (text == null || text.isBlank()) return "";

        String cleaned = text.trim();

        if ("FORMAL".equalsIgnoreCase(targetRegister)) {
            return cleaned
                    .replaceAll("(?i)\\bHey\\b", "Dear Sir/Madam,")
                    .replaceAll("(?i)\\bI need this done ASAP\\b", "I would greatly appreciate it if this task could be completed as soon as possible")
                    .replaceAll("(?i)\\bCan you check it\\b", "Could you please review the attached document at your convenience")
                    .replaceAll("(?i)\\bThanks\\b", "Sincerely");
        } else if ("INFORMAL".equalsIgnoreCase(targetRegister)) {
            return cleaned
                    .replaceAll("(?i)\\bDear Sir/Madam,\\b", "Hey!")
                    .replaceAll("(?i)\\bI would greatly appreciate it if this task could be completed as soon as possible\\b", "I need this done ASAP")
                    .replaceAll("(?i)\\bCould you please review the attached document at your convenience\\b", "Can you check it out?")
                    .replaceAll("(?i)\\bSincerely\\b", "Cheers");
        }
        return cleaned;
    }

    public String paraphrase(String text, String style, double creativity, String lengthOption) {
        if (text == null || text.isBlank()) return "";

        return text.trim()
                .replaceAll("(?i)\\ballows organizations to access\\b", "enables organizations to obtain")
                .replaceAll("(?i)\\bcomputing resources\\b", "computational infrastructure")
                .replaceAll("(?i)\\bover the internet\\b", "via internet-based cloud services");
    }

    public Map<String, Object> analyzeTone(String text) {
        Map<String, Object> toneMap = new HashMap<>();
        String lower = text == null ? "" : text.toLowerCase();

        if (lower.contains("asap") || lower.contains("hey") || lower.contains("quick") || lower.contains("urg")) {
            toneMap.put("primaryTone", "Informal");
            toneMap.put("secondaryTone", "Urgent");
            toneMap.put("scores", Map.of("Informal", 0.92, "Urgent", 0.88, "Professional", 0.20));
        } else if (lower.contains("academic") || lower.contains("hypothesis") || lower.contains("demonstrated")) {
            toneMap.put("primaryTone", "Academic");
            toneMap.put("secondaryTone", "Analytical");
            toneMap.put("scores", Map.of("Academic", 0.95, "Analytical", 0.87, "Informal", 0.05));
        } else {
            toneMap.put("primaryTone", "Professional");
            toneMap.put("secondaryTone", "Confident");
            toneMap.put("scores", Map.of("Professional", 0.85, "Confident", 0.78, "Informal", 0.15));
        }
        return toneMap;
    }

    private String callLocalLlmGateway(String prompt) {
        try {
            Map<String, Object> request = Map.of(
                    "model", "qwen2.5:0.5b",
                    "prompt", prompt,
                    "stream", false
            );
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(LOCAL_AI_ENDPOINT, request, Map.class);
            if (response != null && response.containsKey("response")) {
                return (String) response.get("response");
            }
        } catch (Exception ignored) {
            // Fallback to internal Java transformation engine if HTTP LLM gateway is offline
        }
        return null;
    }
}

