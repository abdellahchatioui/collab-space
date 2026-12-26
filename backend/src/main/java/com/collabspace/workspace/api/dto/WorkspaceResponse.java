package com.collabspace.workspace.api.dto;

import com.collabspace.workspace.domain.Workspace;

import java.time.OffsetDateTime;
import java.util.UUID;

public class WorkspaceResponse {

    private UUID id;
    private String name;
    private String description;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private long version;

    public WorkspaceResponse() {
    }

    public WorkspaceResponse(Workspace workspace) {

        this.id = workspace.getId();
        this.name = workspace.getName();
        this.description = workspace.getDescription();
        this.createdAt = workspace.getCreatedAt();
        this.updatedAt = workspace.getUpdatedAt();
        this.version = workspace.getVersion();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }
}