package com.cohobby.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * A hobby group (FR-2.1). "group" is a reserved word in SQL, so the table is hobby_group.
 * The owner is not stored here: it is the member whose role is {@link MemberRole#OWNER}.
 */
@Entity
@Table(name = "hobby_group")
public class HobbyGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private TagCategory category;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupRoleSlot> roleSlots = new ArrayList<>();

    protected HobbyGroup() {
    }

    public HobbyGroup(String name, String description, TagCategory category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    /** Adds the creator as the group's single OWNER. */
    public GroupMember addOwner(UUID userId, SkillRole skillRole) {
        GroupMember owner = new GroupMember(this, userId, MemberRole.OWNER, skillRole);
        members.add(owner);
        return owner;
    }

    /**
     * Adds a user as a MEMBER who fills the given open vacancy of this group. The caller checks
     * first that the slot is open and that the user is not a member yet.
     */
    public GroupMember addMember(UUID userId, GroupRoleSlot slot) {
        if (slot.getGroup() != this) {
            throw new IllegalArgumentException("Role slot " + slot.getId() + " belongs to another group");
        }
        GroupMember member = new GroupMember(this, userId, MemberRole.MEMBER, slot.getSkillRole());
        members.add(member);
        slot.fill(member);
        return member;
    }

    /** Whether this user is already a member (OWNER or MEMBER) of the group. */
    public boolean hasMember(UUID userId) {
        return members.stream().anyMatch(member -> member.getUserId().equals(userId));
    }

    /** Whether this user is the group's OWNER. */
    public boolean isOwnedBy(UUID userId) {
        return members.stream().anyMatch(member ->
                member.getMemberRole() == MemberRole.OWNER && member.getUserId().equals(userId));
    }

    /** Adds an open vacancy for this skill role. */
    public GroupRoleSlot addOpenRole(SkillRole skillRole) {
        GroupRoleSlot slot = new GroupRoleSlot(this, skillRole);
        roleSlots.add(slot);
        return slot;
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

    public TagCategory getCategory() {
        return category;
    }

    public List<GroupMember> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<GroupRoleSlot> getRoleSlots() {
        return Collections.unmodifiableList(roleSlots);
    }
}
