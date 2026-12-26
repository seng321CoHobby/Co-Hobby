package com.cohobby.controller;

import com.cohobby.config.DemoSignIn;
import com.cohobby.dto.DevTokenRequest;
import com.cohobby.dto.DevTokenResponse;
import com.cohobby.service.DevTokenService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/v1/dev/token: returns a signed token without a password, for the public demo and tests.
 * Only registered when the demo sign-in is on, and not part of api/openapi.yaml.
 */
@RestController
@DemoSignIn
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
