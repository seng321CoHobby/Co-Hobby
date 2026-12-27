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
 * A hobbyist's request to fill a role of a group (US-10). The category_id column is a copy of the
 * group's category, like in {@link GroupMember}.
 */
@Entity
@Table(name = "join_request")
public class JoinRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private HobbyGroup group;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_role_id")
    private SkillRole skillRole;

    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JoinRequestStatus status = JoinRequestStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "answered_at")
    private Instant answeredAt;

    @Column(name = "read_at")
    private Instant readAt;

    protected JoinRequest() {
    }

    public JoinRequest(HobbyGroup group, UUID userId, SkillRole skillRole, String message) {
        this.group = group;
        this.categoryId = group.getCategory().getId();
        this.userId = userId;
        this.skillRole = skillRole;
        this.message = message;
        this.createdAt = Instant.now();
    }

    /** Gives the request its final status. The caller checks first that it is pending. */
    public void answer(JoinRequestStatus answer) {
        if (!isPending() || answer == JoinRequestStatus.PENDING) {
            throw new IllegalStateException("Join request " + id + " cannot go from " + status + " to " + answer);
        }
        this.status = answer;
        this.answeredAt = Instant.now();
    }

    public boolean isPending() {
        return status == JoinRequestStatus.PENDING;
    }

    /** Whether there is an answer that the requester has not seen. */
    public boolean isUnread() {
        return answeredAt != null && readAt == null;
    }

    public UUID getId() {
        return id;
    }

    public HobbyGroup getGroup() {
        return group;
    }

    public UUID getUserId() {
        return userId;
    }

    public SkillRole getSkillRole() {
        return skillRole;
    }

    public String getMessage() {
        return message;
    }

    public JoinRequestStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getAnsweredAt() {
        return answeredAt;
    }
}
