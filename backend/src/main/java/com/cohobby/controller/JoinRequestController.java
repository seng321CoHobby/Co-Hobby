package com.cohobby.controller;

import com.cohobby.dto.JoinRequestResponse;
import com.cohobby.dto.JoinRequestSummaryResponse;
import com.cohobby.dto.NewJoinRequest;
import com.cohobby.service.JoinRequestService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Join requests (US-10, US-11). Every operation, also the reads, needs a Bearer JWT. */
@RestController
public class JoinRequestController {

    private final JoinRequestService joinRequestService;

    public JoinRequestController(JoinRequestService joinRequestService) {
        this.joinRequestService = joinRequestService;
    }

    @PostMapping("/groups/{groupId}/join-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public JoinRequestResponse requestToJoin(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
                                             @Valid @RequestBody NewJoinRequest body) {
        return joinRequestService.requestToJoin(userId(jwt), groupId, body);
    }

    @GetMapping("/join-requests/received")
    public List<JoinRequestResponse> listReceivedJoinRequests(@AuthenticationPrincipal Jwt jwt) {
        return joinRequestService.listReceived(userId(jwt));
    }

    @GetMapping("/join-requests/sent")
    public List<JoinRequestResponse> listSentJoinRequests(@AuthenticationPrincipal Jwt jwt) {
        return joinRequestService.listSent(userId(jwt));
    }

    @PostMapping("/join-requests/sent/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markJoinRequestAnswersRead(@AuthenticationPrincipal Jwt jwt) {
        joinRequestService.markAnswersRead(userId(jwt));
    }

    @GetMapping("/join-requests/summary")
    public JoinRequestSummaryResponse getJoinRequestSummary(@AuthenticationPrincipal Jwt jwt) {
        return joinRequestService.summary(userId(jwt));
    }

    @PostMapping("/join-requests/{requestId}/approve")
    public JoinRequestResponse approveJoinRequest(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID requestId) {
        return joinRequestService.approve(userId(jwt), requestId);
    }

    @PostMapping("/join-requests/{requestId}/deny")
    public JoinRequestResponse denyJoinRequest(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID requestId) {
        return joinRequestService.deny(userId(jwt), requestId);
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
