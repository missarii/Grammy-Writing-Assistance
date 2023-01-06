package com.grammy.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "document_versions")
public class DocumentVersion {

    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    @JsonIgnore
    private Document document;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    private String changeSummary;
    private Instant createdAt = Instant.now();

    public DocumentVersion() {}

    public DocumentVersion(Document document, int versionNumber, String content, String changeSummary) {
        this.document = document;
        this.versionNumber = versionNumber;
        this.content = content;
        this.changeSummary = changeSummary;
    }

    public UUID getId() { return id; }
    public Document getDocument() { return document; }
    public int getVersionNumber() { return versionNumber; }
    public String getContent() { return content; }
    public String getChangeSummary() { return changeSummary; }
    public Instant getCreatedAt() { return createdAt; }
}
