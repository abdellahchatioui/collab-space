package com.collabspace.workspace.repository;

import com.collabspace.workspace.domain.Workspace;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class WorkspaceRepository {

    @PersistenceContext(unitName = "CollabSpacePU")
    private EntityManager entityManager;

    public void save(Workspace workspace) {
        entityManager.persist(workspace);
    }

    public Optional<Workspace> findById(UUID id) {
        return Optional.ofNullable(
                entityManager.find(Workspace.class, id)
        );
    }

    public List<Workspace> findAll() {
        return entityManager
                .createQuery(
                        "SELECT w FROM Workspace w ORDER BY w.createdAt DESC",
                        Workspace.class
                )
                .getResultList();
    }

    public boolean deleteById(UUID id) {

        Workspace workspace = entityManager.find(
                Workspace.class,
                id
        );

        if (workspace == null) {
            return false;
        }

        entityManager.remove(workspace);

        return true;
    }
}