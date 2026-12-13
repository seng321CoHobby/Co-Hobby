package com.cohobby.service;

import com.cohobby.domain.Profile;
import com.cohobby.domain.ProfileMediaUrl;
import com.cohobby.domain.SkillRole;
import com.cohobby.dto.HttpUrlValidator;
import com.cohobby.dto.NewProfile;
import com.cohobby.dto.ProfileResponse;
import com.cohobby.error.BadRequestException;
import com.cohobby.repository.ProfileRepository;
import com.cohobby.repository.SkillRoleRepository;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Profile creation (FR-1.2, UC-01). */
@Service
public class ProfileService {

    /** Unique constraint on profile.user_id (V1__initial_schema.sql). */
    private static final String ONE_PROFILE_PER_USER = "uq_profile_user";

    private final ProfileRepository profileRepository;
    private final SkillRoleRepository skillRoleRepository;

    public ProfileService(ProfileRepository profileRepository, SkillRoleRepository skillRoleRepository) {
        this.profileRepository = profileRepository;
        this.skillRoleRepository = skillRoleRepository;
    }

    /**
     * Creates the caller's profile. createProfile only has 400 and 401 as error responses, so a
     * second profile for the same user is a 400 with the code PROFILE_EXISTS, also when the two
     * requests arrive at the same time.
     */
    @Transactional
    public ProfileResponse createProfile(UUID userId, NewProfile request) {
        String displayName = required("displayName", request.displayName());
        String categoryName = required("primaryCategory", request.primaryCategory());
        String roleName = required("skillRole", request.skillRole());
        List<String> mediaUrls = validMediaUrls(request.mediaUrls());

        if (profileRepository.existsByUserId(userId)) {
            throw profileExists();
        }
        SkillRole skillRole = skillRoleRepository.findByCategoryNameAndName(categoryName, roleName)
                .orElseThrow(() -> new BadRequestException(
                        "skillRole " + roleName + " is not a role of the category " + categoryName + "."));

        String bio = request.bio() == null || request.bio().isBlank() ? null : request.bio().strip();
        Profile profile = new Profile(userId, displayName, bio, skillRole);
        mediaUrls.forEach(profile::addMediaUrl);

        try {
            // Flush now, so that a constraint violation is thrown here and not at commit.
            return toResponse(profileRepository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException ex) {
            // Another request of this user saved first, after the check above.
            if (String.valueOf(ex.getMostSpecificCause().getMessage()).contains(ONE_PROFILE_PER_USER)) {
                throw profileExists();
            }
            throw ex;
        }
    }

    private static BadRequestException profileExists() {
        return new BadRequestException("Profile Already Exists", "PROFILE_EXISTS", "You already have a profile.");
    }

    private static String required(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(field + " is required");
        }
        return value.strip();
    }

    private static List<String> validMediaUrls(List<String> urls) {
        if (urls == null) {
            return List.of();
        }
        if (!urls.stream().allMatch(HttpUrlValidator::isHttpUrl)) {
            throw new BadRequestException("mediaUrls must contain only full http or https URLs");
        }
        if (new HashSet<>(urls).size() != urls.size()) {
            throw new BadRequestException("mediaUrls must not contain the same URL twice");
        }
        return urls;
    }

    private static ProfileResponse toResponse(Profile profile) {
        return new ProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getDisplayName(),
                profile.getBio(),
                profile.getCategory().getName(),
                profile.getSkillRole().getName(),
                profile.getMediaUrls().stream().map(ProfileMediaUrl::getUrl).toList());
    }
}
