package com.cohobby.support;

import static org.assertj.core.api.Assertions.assertThat;

import com.cohobby.support.OpenApiContract.ProblemSchema;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultMatcher;

/**
 * Checks that an error response is a Problem as api/openapi.yaml defines it (NFR-R-02):
 * application/problem+json, every required property present, no other properties, the declared
 * types, and {@code status} equal to the HTTP status.
 *
 * <pre>
 * mockMvc.perform(...).andExpect(status().isBadRequest()).andExpect(ProblemAssertions.problem("INVALID_INPUT"));
 * </pre>
 */
public final class ProblemAssertions {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final ProblemSchema SCHEMA = OpenApiContract.problemSchema();

    private ProblemAssertions() {
    }

    /** A Problem response with this code. */
    public static ResultMatcher problem(String code) {
        return result -> {
            String contentType = result.getResponse().getContentType();
            assertThat(contentType).as("Content-Type").isNotNull();
            assertThat(MediaType.parseMediaType(contentType).isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .as("Content-Type %s is application/problem+json", contentType).isTrue();
            JsonNode body = JSON.readTree(result.getResponse().getContentAsString());
            assertMatchesSchema(body);
            assertThat(body.get("status").asInt()).as("status property").isEqualTo(result.getResponse().getStatus());
            assertThat(body.get("code").asText()).as("code property").isEqualTo(code);
        };
    }

    /** Checks a Problem body against the schema, e.g. one serialized outside MockMvc. */
    public static void assertMatchesSchema(JsonNode body) {
        assertThat(body.isObject()).as("Problem body is a JSON object: %s", body).isTrue();
        List<String> names = new ArrayList<>();
        body.fieldNames().forEachRemaining(names::add);
        assertThat(names).as("Problem properties").containsAll(SCHEMA.required());
        assertThat(SCHEMA.propertyTypes().keySet()).as("properties allowed by the Problem schema").containsAll(names);
        for (String name : names) {
            JsonNode value = body.get(name);
            String type = SCHEMA.propertyTypes().get(name);
            switch (type) {
                case "string" -> assertThat(value.isTextual()).as("%s is a string", name).isTrue();
                case "integer" -> assertThat(value.isIntegralNumber()).as("%s is an integer", name).isTrue();
                default -> throw new IllegalStateException("Problem property type " + type + " is not checked yet");
            }
        }
    }
}
