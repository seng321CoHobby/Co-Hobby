package com.cohobby.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

/**
 * A vacancy for one skill role in a group (neededRoles). It is open while no member fills it.
 * The category_id column is a copy of the group's category, like in {@link GroupMember}.
 */
@Entity
@Table(name = "group_role_slot")
public class GroupRoleSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private HobbyGroup group;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_role_id")
    private SkillRole skillRole;

    /** The member who filled the vacancy, or null while it is open (filled in US-04). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private GroupMember member;

    protected GroupRoleSlot() {
    }

    GroupRoleSlot(HobbyGroup group, SkillRole skillRole) {
        this.group = group;
        this.categoryId = group.getCategory().getId();
        this.skillRole = skillRole;
    }

    public UUID getId() {
        return id;
    }

    public HobbyGroup getGroup() {
        return group;
    }

    public SkillRole getSkillRole() {
        return skillRole;
    }

    public GroupMember getMember() {
        return member;
    }

    public boolean isOpen() {
        return member == null;
    }

    /** Fills this vacancy with the given member. The caller checks first that it is open. */
    void fill(GroupMember newMember) {
        if (!isOpen()) {
            throw new IllegalStateException("Role slot " + id + " is already filled");
        }
        this.member = newMember;
    }
}
