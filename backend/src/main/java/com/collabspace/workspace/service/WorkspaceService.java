package com.collabspace.workspace.service;

import com.collabspace.workspace.domain.Workspace;
import com.collabspace.workspace.repository.WorkspaceRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class WorkspaceService {

    @Inject
    private WorkspaceRepository workspaceRepository;

    @Transactional
    public Workspace create(String name, String description) {

        String normalizedName = name.strip();
        String normalizedDescription = normalizeDescription(description);

        Workspace workspace = new Workspace(
                normalizedName,
                normalizedDescription
        );

        workspaceRepository.save(workspace);

        return workspace;
    }

    @Transactional
    public List<Workspace> findAll() {
        return workspaceRepository.findAll();
    }

    @Transactional
    public Optional<Workspace> findById(UUID id) {
        return workspaceRepository.findById(id);
    }

    @Transactional
    public Optional<Workspace> update(
            UUID id,
            String name,
            String description
    ) {

        return workspaceRepository.findById(id)
                .map(workspace -> {

                    workspace.updateDetails(
                            name.strip(),
                            normalizeDescription(description)
                    );

                    return workspace;
                });
    }

    @Transactional
    public boolean delete(UUID id) {
        return workspaceRepository.deleteById(id);
    }

    private String normalizeDescription(String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        return description.strip();
    }
}