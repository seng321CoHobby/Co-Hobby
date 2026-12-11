package com.cohobby.service;

import com.cohobby.domain.GroupMember;
import com.cohobby.domain.GroupRoleSlot;
import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.MemberRole;
import com.cohobby.domain.SkillRole;
import com.cohobby.domain.TagCategory;
import com.cohobby.dto.GroupListingResponse;
import com.cohobby.dto.GroupMemberResponse;
import com.cohobby.dto.NewGroupListing;
import com.cohobby.error.BadRequestException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.TagCategoryRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Group creation (FR-2.1, UC-02) and group search (FR-2.2, UC-03). */
@Service
public class GroupService {

    private final HobbyGroupRepository groupRepository;
    private final TagCategoryRepository categoryRepository;

    public GroupService(HobbyGroupRepository groupRepository, TagCategoryRepository categoryRepository) {
        this.groupRepository = groupRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Creates a group with its open roles and stores the creator as its OWNER, in one transaction.
     * The category and every role must be predefined tags, and each needed role may appear only
     * once (a group has one vacancy per role). The creator may also look for a second player of
     * their own role.
     */
    @Transactional
    public GroupListingResponse createGroup(UUID creatorId, NewGroupListing request) {
        String groupName = required("groupName", request.groupName());
        String categoryName = required("category", request.category());
        String creatorRoleName = required("creatorSkillRole", request.creatorSkillRole());
        List<String> neededRoleNames = neededRoles(request.neededRoles());

        TagCategory category = categoryRepository.findByName(categoryName)
                .orElseThrow(() -> new BadRequestException("category " + categoryName + " is not a known category."));
        SkillRole creatorRole = roleOf(category, "creatorSkillRole", creatorRoleName);
        List<SkillRole> neededRoles = new ArrayList<>();
        for (String roleName : neededRoleNames) {
            neededRoles.add(roleOf(category, "neededRoles", roleName));
        }

        String description = request.description() == null || request.description().isBlank()
                ? null : request.description().strip();
        HobbyGroup group = new HobbyGroup(groupName, description, category);
        group.addOwner(creatorId, creatorRole);
        neededRoles.forEach(group::addOpenRole);

        // Flush now, so that a constraint violation is thrown here and not at commit.
        return toResponse(groupRepository.saveAndFlush(group));
    }

    /**
     * The groups of a category that still have an open role, or only those with an open
     * {@code seekingRole} vacancy when it is given (listAvailableGroups, public). A missing or
     * unknown category, or a role that is not one of the category's roles, is a 400; no match
     * is an empty list.
     */
    @Transactional(readOnly = true)
    public List<GroupListingResponse> listAvailableGroups(String categoryName, String seekingRoleName) {
        String name = required("category", categoryName);
        TagCategory category = categoryRepository.findByName(name)
                .orElseThrow(() -> new BadRequestException("category " + name + " is not a known category."));
        SkillRole seekingRole = seekingRoleName == null || seekingRoleName.isBlank()
                ? null : roleOf(category, "seekingRole", seekingRoleName.strip());
        return groupRepository.findWithOpenRole(category, seekingRole).stream()
                .map(GroupService::toResponse)
                .toList();
    }

    /** The response for a group: the owner first, open roles in getTags order. */
    static GroupListingResponse toResponse(HobbyGroup group) {
        GroupMember owner = group.getMembers().stream()
                .filter(member -> member.getMemberRole() == MemberRole.OWNER)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Group " + group.getId() + " has no OWNER"));
        List<String> openRoles = group.getRoleSlots().stream()
                .filter(GroupRoleSlot::isOpen)
                .map(GroupRoleSlot::getSkillRole)
                .sorted(Comparator.comparing(SkillRole::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(SkillRole::getName)
                .toList();
        List<GroupMemberResponse> members = group.getMembers().stream()
                .sorted(Comparator.comparing(member -> member.getMemberRole() != MemberRole.OWNER))
                .map(member -> new GroupMemberResponse(
                        member.getUserId(), member.getMemberRole(), member.getSkillRole().getName()))
                .toList();
        return new GroupListingResponse(
                group.getId(),
                group.getName(),
                group.getDescription(),
                group.getCategory().getName(),
                owner.getSkillRole().getName(),
                openRoles,
                members);
    }

    private static SkillRole roleOf(TagCategory category, String field, String roleName) {
        return category.getRoles().stream()
                .filter(role -> role.getName().equals(roleName))
                .findFirst()
                .orElseThrow(() -> new BadRequestException(
                        field + ": " + roleName + " is not a role of the category " + category.getName() + "."));
    }

    private static List<String> neededRoles(List<String> roles) {
        if (roles == null || roles.isEmpty()) {
            throw new BadRequestException("neededRoles must contain at least one role");
        }
        List<String> names = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String role : roles) {
            String name = required("neededRoles", role);
            if (!seen.add(name)) {
                throw new BadRequestException("neededRoles must not contain " + name + " twice");
            }
            names.add(name);
        }
        return names;
    }

    private static String required(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(field + " is required");
        }
        return value.strip();
    }
}
