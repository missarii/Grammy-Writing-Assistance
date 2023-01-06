package com.grammy.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    private UUID id = UUID.randomUUID();

    @Column(nullable = false)
    private String title = "Untitled Document";

    @Column(columnDefinition = "TEXT")
    private String content = "";

    @Column(name = "current_version")
    private int currentVersion = 1;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("versionNumber DESC")
    private List<DocumentVersion> versions = new ArrayList<>();

    public Document() {}

    public Document(String title, String content) {
        this.title = title;
        this.content = content;
        this.versions.add(new DocumentVersion(this, 1, content, "Initial Draft"));
    }

    public void addVersion(String newContent, String changeSummary) {
        this.content = newContent;
        this.currentVersion++;
        this.updatedAt = Instant.now();
        this.versions.add(new DocumentVersion(this, this.currentVersion, newContent, changeSummary));
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getCurrentVersion() { return currentVersion; }
    public void setCurrentVersion(int currentVersion) { this.currentVersion = currentVersion; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public List<DocumentVersion> getVersions() { return versions; }
}
