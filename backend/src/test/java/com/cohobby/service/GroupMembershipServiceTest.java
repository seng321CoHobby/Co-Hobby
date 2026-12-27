package com.cohobby.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cohobby.domain.GroupRoleSlot;
import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.MemberRole;
import com.cohobby.domain.SkillRole;
import com.cohobby.domain.TagCategory;
import com.cohobby.dto.AddMemberRequest;
import com.cohobby.dto.GroupListingResponse;
import com.cohobby.dto.GroupMemberResponse;
import com.cohobby.error.ApiException;
import com.cohobby.error.BadRequestException;
import com.cohobby.error.ConflictException;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.JoinRequestRepository;
import com.cohobby.repository.ProfileRepository;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class GroupMembershipServiceTest {

    private static final UUID OWNER_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
    private static final UUID USER_ID = UUID.fromString("7c9e6679-7425-40de-944b-e07fc1f90ae7");
    private static final UUID GROUP_ID = UUID.fromString("b3c2a1d0-1111-4c3b-9a5e-0123456789ab");

    @Mock
    private HobbyGroupRepository groupRepository;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private JoinRequestRepository joinRequestRepository;

    @InjectMocks
    private GroupMembershipService membershipService;

    private HobbyGroup group;

    @BeforeEach
    void bandLookingForADrummerAndAVocalist() {
        TagCategory music = new TagCategory("Music");
        SkillRole guitarist = role(music, "Guitarist");
        SkillRole drummer = role(music, "Drummer");
        SkillRole vocalist = role(music, "Vocalist");
        group = new HobbyGroup("Ankara Indie Collective", null, music);
        group.addOwner(OWNER_ID, guitarist);
        group.addOpenRole(drummer);
        group.addOpenRole(vocalist);
    }

    @Test
    void ownerFillsAnOpenRoleWithANewMember() {
        groupExists();
        userExists(USER_ID);
        when(groupRepository.saveAndFlush(group)).thenReturn(group);

        GroupListingResponse response = membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(USER_ID, " Drummer "));

        assertThat(response.members()).containsExactly(
                new GroupMemberResponse(OWNER_ID, MemberRole.OWNER, "Guitarist"),
                new GroupMemberResponse(USER_ID, MemberRole.MEMBER, "Drummer"));
        assertThat(response.neededRoles()).containsExactly("Vocalist");
        GroupRoleSlot drummerSlot = group.getRoleSlots().get(0);
        assertThat(drummerSlot.isOpen()).isFalse();
        assertThat(drummerSlot.getMember().getUserId()).isEqualTo(USER_ID);
    }

    @Test
    void unknownGroupIs404() {
        when(groupRepository.findByIdForUpdate(GROUP_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(USER_ID, "Drummer")))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(GROUP_ID.toString());
        verify(groupRepository, never()).saveAndFlush(any());
    }

    @Test
    void nonOwnerIs403() {
        groupExists();

        assertThatThrownBy(() -> membershipService.addMember(USER_ID, GROUP_ID,
                new AddMemberRequest(USER_ID, "Drummer")))
                .isInstanceOf(ForbiddenException.class);
        verify(groupRepository, never()).saveAndFlush(any());
    }

    @Test
    void existingMemberWhoIsNotTheOwnerIs403() {
        groupExists();
        userExists(USER_ID);
        when(groupRepository.saveAndFlush(group)).thenReturn(group);
        membershipService.addMember(OWNER_ID, GROUP_ID, new AddMemberRequest(USER_ID, "Drummer"));

        assertThatThrownBy(() -> membershipService.addMember(USER_ID, GROUP_ID,
                new AddMemberRequest(UUID.randomUUID(), "Vocalist")))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void roleThatTheGroupDoesNotNeedIs400() {
        groupExists();

        assertThatThrownBy(() -> membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(USER_ID, "Bassist")))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("skillRole Bassist is not a needed role of this group.");
    }

    @Test
    void unknownUserIs404() {
        groupExists();
        when(profileRepository.existsByUserId(USER_ID)).thenReturn(false);

        assertThatThrownBy(() -> membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(USER_ID, "Drummer")))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(USER_ID.toString());
        verify(groupRepository, never()).saveAndFlush(any());
    }

    @Test
    void duplicateMemberIs409() {
        groupExists();
        userExists(USER_ID);
        when(groupRepository.saveAndFlush(group)).thenReturn(group);
        membershipService.addMember(OWNER_ID, GROUP_ID, new AddMemberRequest(USER_ID, "Drummer"));

        assertThatThrownBy(() -> membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(USER_ID, "Vocalist")))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ApiException) ex).getCode()).isEqualTo("ALREADY_MEMBER");
        assertThat(group.getRoleSlots().get(1).isOpen()).isTrue();
    }

    @Test
    void ownerAddingThemselvesIs409() {
        groupExists();
        userExists(OWNER_ID);

        assertThatThrownBy(() -> membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(OWNER_ID, "Drummer")))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ApiException) ex).getCode()).isEqualTo("ALREADY_MEMBER");
    }

    @Test
    void filledRoleIs409RoleSlotFull() {
        groupExists();
        UUID secondDrummer = UUID.randomUUID();
        userExists(USER_ID);
        userExists(secondDrummer);
        when(groupRepository.saveAndFlush(group)).thenReturn(group);
        membershipService.addMember(OWNER_ID, GROUP_ID, new AddMemberRequest(USER_ID, "Drummer"));

        assertThatThrownBy(() -> membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(secondDrummer, "Drummer")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("The Drummer vacancy has already been filled.")
                .extracting(ex -> ((ApiException) ex).getCode()).isEqualTo("ROLE_SLOT_FULL");
        assertThat(group.getMembers()).hasSize(2);
    }

    @Test
    void membershipRejectedByTheDatabaseIs409() {
        groupExists();
        userExists(USER_ID);
        when(groupRepository.saveAndFlush(group)).thenThrow(new DataIntegrityViolationException("insert",
                new SQLException("duplicate key value violates unique constraint \"uq_group_member_user\"")));

        assertThatThrownBy(() -> membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(USER_ID, "Drummer")))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ApiException) ex).getCode()).isEqualTo("ALREADY_MEMBER");
    }

    @Test
    void otherDatabaseErrorsAreRethrown() {
        groupExists();
        userExists(USER_ID);
        DataIntegrityViolationException other = new DataIntegrityViolationException("insert",
                new SQLException("violates foreign key constraint \"fk_group_member_skill_role\""));
        when(groupRepository.saveAndFlush(group)).thenThrow(other);

        assertThatThrownBy(() -> membershipService.addMember(OWNER_ID, GROUP_ID,
                new AddMemberRequest(USER_ID, "Drummer")))
                .isSameAs(other);
    }

    private void groupExists() {
        when(groupRepository.findByIdForUpdate(GROUP_ID)).thenReturn(Optional.of(group));
    }

    private void userExists(UUID userId) {
        when(profileRepository.existsByUserId(userId)).thenReturn(true);
    }

    private static SkillRole role(TagCategory category, String name) {
        SkillRole role = new SkillRole(category, name);
        category.getRoles().add(role);
        return role;
    }
}
