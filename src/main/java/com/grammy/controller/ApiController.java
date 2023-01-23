package com.grammy.controller;

import com.grammy.dto.AnalysisResponseDto;
import com.grammy.model.Document;
import com.grammy.model.UserDictionaryEntry;
import com.grammy.repository.DocumentRepository;
import com.grammy.repository.UserDictionaryRepository;
import com.grammy.service.AnalysisOrchestratorService;
import com.grammy.service.LocalAiService;
import com.grammy.service.SimilarityService;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final DocumentRepository documentRepository;
    private final UserDictionaryRepository dictionaryRepository;
    private final AnalysisOrchestratorService orchestratorService;
    private final LocalAiService aiService;
    private final UUID defaultUserId = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final SimilarityService similarityService;

    public ApiController(DocumentRepository documentRepository,
                         UserDictionaryRepository dictionaryRepository,
                         AnalysisOrchestratorService orchestratorService,
                         LocalAiService aiService,
                         SimilarityService similarityService) {
        this.documentRepository = documentRepository;
        this.dictionaryRepository = dictionaryRepository;
        this.orchestratorService = orchestratorService;
        this.aiService = aiService;
        this.similarityService = similarityService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponseDto> analyze(@RequestBody Map<String, String> payload) {
        String content = payload.getOrDefault("content", "");
        String docIdStr = payload.get("documentId");
        UUID docId = docIdStr != null ? UUID.fromString(docIdStr) : UUID.randomUUID();
        return ResponseEntity.ok(orchestratorService.analyze(docId, defaultUserId, content));
    }

    @PostMapping("/similarity")
    public ResponseEntity<Map<String, Object>> checkSimilarity(@RequestBody Map<String, String> req) {
        String content = req.getOrDefault("content", "");
        String docIdStr = req.get("documentId");
        UUID docId = docIdStr != null ? UUID.fromString(docIdStr) : UUID.randomUUID();
        return ResponseEntity.ok(similarityService.checkInternalSimilarity(docId, content));
    }

    @GetMapping("/document/{id}/history")
    public ResponseEntity<List<Map<String, Object>>> getDocumentHistory(@PathVariable UUID id) {
        Optional<Document> docOpt = documentRepository.findById(id);
        if (docOpt.isEmpty()) return ResponseEntity.notFound().build();

        List<Map<String, Object>> versions = docOpt.get().getVersions().stream()
                .map(v -> Map.<String, Object>of(
                        "versionNumber", v.getVersionNumber(),
                        "changeSummary", v.getChangeSummary() != null ? v.getChangeSummary() : "Snapshot",
                        "createdAt", v.getCreatedAt().toString(),
                        "contentPreview", v.getContent().length() > 50 ? v.getContent().substring(0, 50) + "..." : v.getContent()
                )).toList();
        return ResponseEntity.ok(versions);
    }

    @PostMapping("/ai/rewrite")
    public ResponseEntity<Map<String, String>> rewrite(@RequestBody Map<String, String> req) {
        String text = req.get("text");
        String style = req.getOrDefault("style", "PROFESSIONAL");
        String result = aiService.rewrite(text, style);
        return ResponseEntity.ok(Map.of("original", text, "result", result, "style", style));
    }

    @PostMapping("/ai/paraphrase")
    public ResponseEntity<Map<String, String>> paraphrase(@RequestBody Map<String, String> req) {
        String text = req.get("text");
        String style = req.getOrDefault("style", "PROFESSIONAL");
        String result = aiService.paraphrase(text, style, 0.7, "SAME");
        return ResponseEntity.ok(Map.of("original", text, "result", result, "style", style));
    }

    @PostMapping("/ai/convert-register")
    public ResponseEntity<Map<String, String>> convertRegister(@RequestBody Map<String, String> req) {
        String text = req.get("text");
        String targetRegister = req.getOrDefault("targetRegister", "FORMAL");
        String result = aiService.convertRegister(text, targetRegister);
        return ResponseEntity.ok(Map.of("original", text, "result", result, "targetRegister", targetRegister));
    }

    @GetMapping("/dictionary")
    public ResponseEntity<List<String>> getDictionary() {
        List<String> words = dictionaryRepository.findByUserId(defaultUserId).stream()
                .map(UserDictionaryEntry::getWord)
                .toList();
        return ResponseEntity.ok(words);
    }

    @PostMapping("/dictionary")
    public ResponseEntity<Map<String, Object>> addWord(@RequestBody Map<String, String> req) {
        String word = req.get("word");
        if (word != null && !word.isBlank()) {
            if (!dictionaryRepository.existsByUserIdAndWord(defaultUserId, word.trim().toLowerCase())) {
                dictionaryRepository.save(new UserDictionaryEntry(defaultUserId, word));
            }
        }
        return ResponseEntity.ok(Map.of("status", "success", "word", word));
    }
}

