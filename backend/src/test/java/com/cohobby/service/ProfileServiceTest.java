package com.cohobby.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cohobby.domain.Profile;
import com.cohobby.domain.ProfileMediaUrl;
import com.cohobby.domain.SkillRole;
import com.cohobby.domain.TagCategory;
import com.cohobby.dto.NewProfile;
import com.cohobby.dto.ProfileResponse;
import com.cohobby.error.BadRequestException;
import com.cohobby.repository.ProfileRepository;
import com.cohobby.repository.SkillRoleRepository;
import java.time.Duration;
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
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    private static final UUID USER_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private SkillRoleRepository skillRoleRepository;

    @InjectMocks
    private ProfileService profileService;

    @Test
    void validProfileIsSavedWithItsLinksInOrder() {
        musicDrummerExists();
        when(profileRepository.saveAndFlush(any(Profile.class))).thenAnswer(call -> call.getArgument(0));

        ProfileResponse response = profileService.createProfile(USER_ID, new NewProfile(
                "  Deniz Yılmaz ", " Drummer in Ankara. ", "Music", "Drummer",
                List.of("https://example.com/one.mp4", "http://example.com/two.mp4")));

        ArgumentCaptor<Profile> saved = ArgumentCaptor.forClass(Profile.class);
        verify(profileRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(saved.getValue().getMediaUrls())
                .extracting(ProfileMediaUrl::getPosition)
                .containsExactly(0, 1);
        assertThat(response.userId()).isEqualTo(USER_ID);
        assertThat(response.displayName()).isEqualTo("Deniz Yılmaz");
        assertThat(response.bio()).isEqualTo("Drummer in Ankara.");
        assertThat(response.primaryCategory()).isEqualTo("Music");
        assertThat(response.skillRole()).isEqualTo("Drummer");
        assertThat(response.mediaUrls())
                .containsExactly("https://example.com/one.mp4", "http://example.com/two.mp4");
    }

    @Test
    void blankBioAndNoLinksAreStoredAsEmpty() {
        musicDrummerExists();
        when(profileRepository.saveAndFlush(any(Profile.class))).thenAnswer(call -> call.getArgument(0));

        ProfileResponse response = profileService.createProfile(USER_ID,
                new NewProfile("Deniz", "   ", "Music", "Drummer", null));

        assertThat(response.bio()).isNull();
        assertThat(response.mediaUrls()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(value = {
            "null, Music, Drummer, displayName",
            "'  ', Music, Drummer, displayName",
            "Deniz, null, Drummer, primaryCategory",
            "Deniz, Music, null, skillRole"
    }, nullValues = "null")
    void missingRequiredFieldIsRejected(String displayName, String category, String role, String field) {
        NewProfile request = new NewProfile(displayName, null, category, role, null);

        assertThatThrownBy(() -> profileService.createProfile(USER_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(field + " is required");
        verify(profileRepository, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"youtube deniz kayit", "ftp://example.com/demo.mp4", "javascript:alert(1)",
            "https:demo", "https://", "/relative/path", "https://example.com/a b", "https://example.com/\u0000"})
    void invalidMediaUrlIsRejected(String url) {
        NewProfile request = new NewProfile("Deniz", null, "Music", "Drummer", Arrays.asList(url));

        assertThatThrownBy(() -> profileService.createProfile(USER_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageStartingWith("mediaUrls");
        verify(profileRepository, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://bücher.de/portfolio", "https://my_band.example.com/", "https://example.com/a|b",
            "HTTPS://Example.com"})
    void workingLinksThatJavaUriRejectsAreAccepted(String url) {
        musicDrummerExists();
        when(profileRepository.saveAndFlush(any(Profile.class))).thenAnswer(call -> call.getArgument(0));

        ProfileResponse response = profileService.createProfile(USER_ID,
                new NewProfile("Deniz", null, "Music", "Drummer", List.of(url)));

        assertThat(response.mediaUrls()).containsExactly(url);
    }

    @Test
    void longInvalidLinkIsRejectedQuickly() {
        NewProfile request = new NewProfile("Deniz", null, "Music", "Drummer",
                List.of("https://" + "a".repeat(50_000) + " "));

        assertTimeoutPreemptively(Duration.ofSeconds(2), () ->
                assertThatThrownBy(() -> profileService.createProfile(USER_ID, request))
                        .isInstanceOf(BadRequestException.class));
    }

    @Test
    void sameLinkTwiceIsRejected() {
        NewProfile request = new NewProfile("Deniz", null, "Music", "Drummer",
                List.of("https://example.com/a", "https://example.com/a"));

        assertThatThrownBy(() -> profileService.createProfile(USER_ID, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("twice");
        verify(profileRepository, never()).saveAndFlush(any());
    }

    @Test
    void roleOutsideTheCategoryIsRejected() {
        when(skillRoleRepository.findByCategoryNameAndName("Short Film", "Drummer")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> profileService.createProfile(USER_ID,
                new NewProfile("Deniz", null, "Short Film", "Drummer", null)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("skillRole Drummer is not a role of the category Short Film.");
        verify(profileRepository, never()).saveAndFlush(any());
    }

    @Test
    void secondProfileForTheSameUserIsRejected() {
        when(profileRepository.existsByUserId(USER_ID)).thenReturn(true);

        assertThatThrownBy(() -> profileService.createProfile(USER_ID,
                new NewProfile("Deniz", null, "Music", "Drummer", null)))
                .isInstanceOfSatisfying(BadRequestException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo("PROFILE_EXISTS"));
        verify(profileRepository, never()).saveAndFlush(any());
    }

    @Test
    void profileSavedByAParallelRequestIsReportedTheSameWay() {
        musicDrummerExists();
        when(profileRepository.saveAndFlush(any(Profile.class))).thenThrow(new DataIntegrityViolationException(
                "duplicate key value violates unique constraint \"uq_profile_user\""));

        assertThatThrownBy(() -> profileService.createProfile(USER_ID,
                new NewProfile("Deniz", null, "Music", "Drummer", null)))
                .isInstanceOfSatisfying(BadRequestException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo("PROFILE_EXISTS"));
    }

    @Test
    void otherConstraintViolationsAreNotHidden() {
        musicDrummerExists();
        DataIntegrityViolationException other = new DataIntegrityViolationException("some other constraint");
        when(profileRepository.saveAndFlush(any(Profile.class))).thenThrow(other);

        assertThatThrownBy(() -> profileService.createProfile(USER_ID,
                new NewProfile("Deniz", null, "Music", "Drummer", null)))
                .isSameAs(other);
    }

    private void musicDrummerExists() {
        SkillRole drummer = new SkillRole(new TagCategory("Music"), "Drummer");
        when(skillRoleRepository.findByCategoryNameAndName("Music", "Drummer")).thenReturn(Optional.of(drummer));
    }
}
