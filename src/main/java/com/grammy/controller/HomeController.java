package com.grammy.controller;

import com.grammy.model.Document;
import com.grammy.repository.DocumentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@Controller
public class HomeController {

    private final DocumentRepository documentRepository;

    public HomeController(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @GetMapping("/")
    public String index(Model model) {
        Document document = new Document("New Document", "She have completed the project yesterday.");
        document = documentRepository.save(document);
        model.addAttribute("documentId", document.getId().toString());
        model.addAttribute("initialContent", document.getContent());
        return "index";
    }

    @GetMapping("/document/{id}")
    public String openDocument(@PathVariable UUID id, Model model) {
        Document document = documentRepository.findById(id).orElseGet(() -> {
            Document d = new Document("New Document", "");
            return documentRepository.save(d);
        });
        model.addAttribute("documentId", document.getId().toString());
        model.addAttribute("initialContent", document.getContent());
        return "index";
    }
}
