package com.cohobby.controller;

import com.cohobby.dto.NewProfile;
import com.cohobby.dto.ProfileResponse;
import com.cohobby.service.ProfileService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** createProfile: POST /api/v1/profiles, Bearer JWT. */
@RestController
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping("/profiles")
    public ResponseEntity<ProfileResponse> createProfile(@AuthenticationPrincipal Jwt jwt,
                                                         @Valid @RequestBody NewProfile body) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.createProfile(userId, body));
    }
}
