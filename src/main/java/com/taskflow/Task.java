package com.taskflow;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;

@Entity
public class Task {

    @Id
    private String id = UUID.randomUUID().toString();

    private String title;
    private String description;
    private String status = "todo";
    private Instant createdAt = Instant.now();

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String t) {
        this.title = t;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String d) {
        this.description = d;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String s) {
        this.status = s;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}