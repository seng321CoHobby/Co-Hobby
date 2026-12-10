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
import java.util.UUID;

/**
 * A user's membership in a group (GroupMember in api/openapi.yaml). The category_id column is a
 * copy of the group's category: the database uses it to check that the skill role belongs to it.
 */
@Entity
@Table(name = "group_member")
public class GroupMember {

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

    @Enumerated(EnumType.STRING)
    @Column(name = "member_role", nullable = false)
    private MemberRole memberRole;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_role_id")
    private SkillRole skillRole;

    protected GroupMember() {
    }

    GroupMember(HobbyGroup group, UUID userId, MemberRole memberRole, SkillRole skillRole) {
        this.group = group;
        this.categoryId = group.getCategory().getId();
        this.userId = userId;
        this.memberRole = memberRole;
        this.skillRole = skillRole;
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

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public SkillRole getSkillRole() {
        return skillRole;
    }
}
