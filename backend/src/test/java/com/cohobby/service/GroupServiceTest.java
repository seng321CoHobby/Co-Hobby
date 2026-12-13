package com.cohobby.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    private static final UUID CREATOR_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");

    @Mock
    private HobbyGroupRepository groupRepository;

    @Mock
    private TagCategoryRepository categoryRepository;

    @InjectMocks
    private GroupService groupService;

    @Test
    void creatorBecomesTheOwnerAndNeededRolesAreOpen() {
        musicExists();
        savedGroupIsReturned();

        GroupListingResponse response = groupService.createGroup(CREATOR_ID, new NewGroupListing(
                "  Ankara Indie Collective ", " Weekend jams. ", "Music", "Guitarist",
                List.of("Drummer", "Vocalist")));

        ArgumentCaptor<HobbyGroup> saved = ArgumentCaptor.forClass(HobbyGroup.class);
        verify(groupRepository).saveAndFlush(saved.capture());
        HobbyGroup group = saved.getValue();
        assertThat(group.getMembers()).singleElement().satisfies(owner -> {
            assertThat(owner.getUserId()).isEqualTo(CREATOR_ID);
            assertThat(owner.getMemberRole()).isEqualTo(MemberRole.OWNER);
            assertThat(owner.getSkillRole().getName()).isEqualTo("Guitarist");
        });
        assertThat(group.getRoleSlots()).allMatch(GroupRoleSlot::isOpen)
                .extracting(slot -> slot.getSkillRole().getName())
                .containsExactly("Drummer", "Vocalist");

        assertThat(response.groupName()).isEqualTo("Ankara Indie Collective");
        assertThat(response.description()).isEqualTo("Weekend jams.");
        assertThat(response.category()).isEqualTo("Music");
        assertThat(response.creatorSkillRole()).isEqualTo("Guitarist");
        assertThat(response.neededRoles()).containsExactly("Drummer", "Vocalist");
        assertThat(response.members())
                .containsExactly(new GroupMemberResponse(CREATOR_ID, MemberRole.OWNER, "Guitarist"));
    }

    @Test
    void blankDescriptionIsStoredAsEmpty() {
        musicExists();
        savedGroupIsReturned();

        GroupListingResponse response = groupService.createGroup(CREATOR_ID,
                new NewGroupListing("Band", "  ", "Music", "Guitarist", List.of("Drummer")));

        assertThat(response.description()).isNull();
    }

    @Test
    void creatorMayLookForASecondPlayerOfTheirOwnRole() {
        musicExists();
        savedGroupIsReturned();

        GroupListingResponse response = groupService.createGroup(CREATOR_ID,
                new NewGroupListing("Two guitars", null, "Music", "Guitarist", List.of("Guitarist")));

        assertThat(response.creatorSkillRole()).isEqualTo("Guitarist");
        assertThat(response.neededRoles()).containsExactly("Guitarist");
    }

    @ParameterizedTest
    @CsvSource(value = {
            "null, Music, Guitarist, groupName",
            "'  ', Music, Guitarist, groupName",
            "Band, null, Guitarist, category",
            "Band, Music, null, creatorSkillRole"
    }, nullValues = "null")
    void missingRequiredFieldIsRejected(String groupName, String category, String creatorRole, String field) {
        NewGroupListing request = new NewGroupListing(groupName, null, category, creatorRole, List.of("Drummer"));

        assertThatThrownBy(() -> groupService.createGroup(CREATOR_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(field + " is required");
        verify(groupRepository, never()).saveAndFlush(any());
    }

    @Test
    void emptyNeededRolesIsRejected() {
        NewGroupListing request = new NewGroupListing("Band", null, "Music", "Guitarist", List.of());

        assertThatThrownBy(() -> groupService.createGroup(CREATOR_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("neededRoles must contain at least one role");
        verify(groupRepository, never()).saveAndFlush(any());
    }

    @Test
    void missingNeededRolesIsRejected() {
        NewGroupListing request = new NewGroupListing("Band", null, "Music", "Guitarist", null);

        assertThatThrownBy(() -> groupService.createGroup(CREATOR_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("neededRoles must contain at least one role");
    }

    @Test
    void blankNeededRoleIsRejected() {
        NewGroupListing request = new NewGroupListing("Band", null, "Music", "Guitarist",
                Arrays.asList("Drummer", " "));

        assertThatThrownBy(() -> groupService.createGroup(CREATOR_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("neededRoles is required");
    }

    @Test
    void sameNeededRoleTwiceIsRejected() {
        NewGroupListing request = new NewGroupListing("Band", null, "Music", "Guitarist",
                List.of("Drummer", " Drummer"));

        assertThatThrownBy(() -> groupService.createGroup(CREATOR_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("neededRoles must not contain Drummer twice");
        verify(groupRepository, never()).saveAndFlush(any());
    }

    @Test
    void unknownCategoryIsRejected() {
        when(categoryRepository.findByName("Painting")).thenReturn(Optional.empty());
        NewGroupListing request = new NewGroupListing("Band", null, "Painting", "Painter", List.of("Drummer"));

        assertThatThrownBy(() -> groupService.createGroup(CREATOR_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("category Painting is not a known category.");
        verify(groupRepository, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @CsvSource({
            "Director, Drummer, creatorSkillRole: Director",
            "Guitarist, Editor, neededRoles: Editor"
    })
    void roleOfAnotherCategoryIsRejected(String creatorRole, String neededRole, String message) {
        musicExists();
        NewGroupListing request = new NewGroupListing("Band", null, "Music", creatorRole, List.of(neededRole));

        assertThatThrownBy(() -> groupService.createGroup(CREATOR_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(message + " is not a role of the category Music.");
        verify(groupRepository, never()).saveAndFlush(any());
    }

    @Test
    void groupWithoutAnOwnerCannotBeShown() {
        HobbyGroup ownerless = new HobbyGroup("Band", null, new TagCategory("Music"));

        assertThatThrownBy(() -> GroupService.toResponse(ownerless))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void ownerIsListedBeforeOtherMembers() {
        TagCategory music = music();
        HobbyGroup group = new HobbyGroup("Band", null, music);
        GroupMember owner = group.addOwner(CREATOR_ID, music.getRoles().get(0));

        GroupListingResponse response = GroupService.toResponse(group);

        assertThat(response.members()).first()
                .extracting(GroupMemberResponse::userId).isEqualTo(owner.getUserId());
        assertThat(response.neededRoles()).isEmpty();
    }

    // ---- listAvailableGroups (US-03) ----

    @Test
    void searchReturnsTheGroupsWithAnOpenSeekingRole() {
        TagCategory music = music();
        when(categoryRepository.findByName("Music")).thenReturn(Optional.of(music));
        HobbyGroup group = new HobbyGroup("Ankara Indie Collective", null, music);
        group.addOwner(CREATOR_ID, role(music, "Guitarist"));
        group.addOpenRole(role(music, "Drummer"));
        when(groupRepository.findWithOpenRole(music, role(music, "Drummer"))).thenReturn(List.of(group));

        List<GroupListingResponse> result = groupService.listAvailableGroups(" Music ", " Drummer ");

        assertThat(result).singleElement().satisfies(listing -> {
            assertThat(listing.groupName()).isEqualTo("Ankara Indie Collective");
            assertThat(listing.creatorSkillRole()).isEqualTo("Guitarist");
            assertThat(listing.neededRoles()).containsExactly("Drummer");
            assertThat(listing.members()).extracting(GroupMemberResponse::memberRole)
                    .containsExactly(MemberRole.OWNER);
        });
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void searchWithoutASeekingRoleLooksForAnyOpenRole(String seekingRole) {
        TagCategory music = music();
        when(categoryRepository.findByName("Music")).thenReturn(Optional.of(music));
        when(groupRepository.findWithOpenRole(music, null)).thenReturn(List.of());

        assertThat(groupService.listAvailableGroups("Music", seekingRole)).isEmpty();
        verify(groupRepository).findWithOpenRole(music, null);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void searchWithoutACategoryIsRejected(String category) {
        assertThatThrownBy(() -> groupService.listAvailableGroups(category, "Drummer"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("category is required");
        verifyNoInteractions(categoryRepository, groupRepository);
    }

    @Test
    void searchInAnUnknownCategoryIsRejected() {
        when(categoryRepository.findByName("Painting")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.listAvailableGroups("Painting", null))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("category Painting is not a known category.");
        verifyNoInteractions(groupRepository);
    }

    @Test
    void searchForARoleOfAnotherCategoryIsRejected() {
        musicExists();

        assertThatThrownBy(() -> groupService.listAvailableGroups("Music", "Director"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("seekingRole: Director is not a role of the category Music.");
        verifyNoInteractions(groupRepository);
    }

    private static SkillRole role(TagCategory category, String name) {
        return category.getRoles().stream().filter(role -> role.getName().equals(name)).findFirst().orElseThrow();
    }

    private void musicExists() {
        TagCategory music = music();
        when(categoryRepository.findByName("Music")).thenReturn(Optional.of(music));
    }

    private void savedGroupIsReturned() {
        when(groupRepository.saveAndFlush(any(HobbyGroup.class))).thenAnswer(call -> call.getArgument(0));
    }

    private static TagCategory music() {
        TagCategory music = new TagCategory("Music");
        for (String role : List.of("Guitarist", "Drummer", "Vocalist", "Bassist")) {
            music.getRoles().add(new SkillRole(music, role));
        }
        return music;
    }
}
