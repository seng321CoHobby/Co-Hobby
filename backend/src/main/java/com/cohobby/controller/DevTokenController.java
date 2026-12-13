package com.cohobby.controller;

import com.cohobby.dto.DevTokenRequest;
import com.cohobby.dto.DevTokenResponse;
import com.cohobby.service.DevTokenService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/v1/dev/token: returns a signed test token for local development and the public demo.
 * Only registered with the {@code dev} and {@code demo} profiles and not part of api/openapi.yaml.
 */
@RestController
@Profile({"dev", "demo"})
public class DevTokenController {

    private final DevTokenService devTokenService;

    public DevTokenController(DevTokenService devTokenService) {
        this.devTokenService = devTokenService;
    }

    @PostMapping("/dev/token")
    public DevTokenResponse issueToken(@RequestBody(required = false) DevTokenRequest request) {
        return devTokenService.issueToken(request == null ? null : request.userId());
    }
}
