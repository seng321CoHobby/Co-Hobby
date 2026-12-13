package com.cohobby.error;

import static org.assertj.core.api.Assertions.assertThat;

import com.cohobby.dto.ProblemResponse;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** Example unit test: plain JUnit 5, no Spring context. */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void conflictExceptionBecomesProblemWithItsCode() {
        ConflictException ex = new ConflictException("Role Vacancy Full", "ROLE_SLOT_FULL",
                "The Drummer vacancy has already been filled.");

        ResponseEntity<ProblemResponse> response = handler.handleApiException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response.getBody()).isEqualTo(new ProblemResponse("Role Vacancy Full", 409, "ROLE_SLOT_FULL",
                "The Drummer vacancy has already been filled."));
    }

    @Test
    void defaultTitlesAndCodesMatchTheirStatus() {
        assertThat(handler.handleApiException(new BadRequestException("x")).getBody())
                .isEqualTo(new ProblemResponse("Invalid Request", 400, "INVALID_INPUT", "x"));
        assertThat(handler.handleApiException(new ForbiddenException("x")).getBody())
                .isEqualTo(new ProblemResponse("Forbidden", 403, "FORBIDDEN", "x"));
        assertThat(handler.handleApiException(new NotFoundException("x")).getBody())
                .isEqualTo(new ProblemResponse("Not Found", 404, "NOT_FOUND", "x"));
    }

    @Test
    void databaseConstraintViolationBecomes409() {
        ResponseEntity<ProblemResponse> response =
                handler.handleDataIntegrity(new DataIntegrityViolationException("duplicate key"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().code()).isEqualTo("CONFLICT");
    }
}
