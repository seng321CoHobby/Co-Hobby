package com.cohobby.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * A group project (ProjectResponse in api/openapi.yaml, FR-3.1). A new project starts in
 * {@link ProgressStage#PLANNING} and is not shared; only COMPLETED projects can be shared.
 */
@Entity
@Table(name = "project")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private HobbyGroup group;

    @Column(nullable = false)
    private String title;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "progress_stage", nullable = false)
    private ProgressStage progressStage;

    @Column(name = "is_shared", nullable = false)
    private boolean shared;

    @Column(name = "shared_at")
    private Instant sharedAt;

    /** Set by the database default on insert. */
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Project() {
    }

    public Project(HobbyGroup group, String title, String description) {
        this.group = group;
        this.title = title;
        this.description = description;
        this.progressStage = ProgressStage.PLANNING;
        this.shared = false;
        this.updatedAt = Instant.now();
    }

    /**
     * Moves the project to the next stage. Callers check {@link ProgressStage#canAdvanceTo} first
     * and answer 409; this guard only stops a caller that forgot to.
     */
    public void advanceTo(ProgressStage target) {
        if (!progressStage.canAdvanceTo(target)) {
            throw new IllegalStateException("Cannot move a project from " + progressStage + " to " + target);
        }
        this.progressStage = target;
        this.updatedAt = Instant.now();
    }

    /**
     * Publishes the project to the public feed. Callers check that the project is COMPLETED first
     * and answer 409; this guard only stops a caller that forgot to. Sharing again keeps the first
     * shared time, so the feed order does not change.
     */
    public void share() {
        if (progressStage != ProgressStage.COMPLETED) {
            throw new IllegalStateException("Cannot share a project in " + progressStage);
        }
        if (shared) {
            return;
        }
        this.shared = true;
        this.sharedAt = Instant.now();
        this.updatedAt = this.sharedAt;
    }

    public UUID getId() {
        return id;
    }

    public HobbyGroup getGroup() {
        return group;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProgressStage getProgressStage() {
        return progressStage;
    }

    public boolean isShared() {
        return shared;
    }

    public Instant getSharedAt() {
        return sharedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
