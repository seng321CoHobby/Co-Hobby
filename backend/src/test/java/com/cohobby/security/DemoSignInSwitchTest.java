package com.cohobby.security;

import static com.cohobby.support.ProblemAssertions.problem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.support.AllControllersWebMvcTest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.NestedTestConfiguration;
import org.springframework.test.context.NestedTestConfiguration.EnclosingConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** The demo sign-in gives out tokens without a password, so it must be gone when it is not wanted. */
@AllControllersWebMvcTest
@TestPropertySource(properties = "cohobby.demo-sign-in.enabled=false")
class DemoSignInSwitchTest {

    @Test
    void givesOutNoTokenWhenSwitchedOff(@Autowired MockMvc mockMvc) throws Exception {
        mockMvc.perform(post("/dev/token"))
                .andExpect(status().isUnauthorized())
                .andExpect(problem("UNAUTHENTICATED"));
    }

    /** Switched on by mistake in a real deployment. */
    @Nested
    @NestedTestConfiguration(EnclosingConfiguration.OVERRIDE) // its own profile and properties only
    @AllControllersWebMvcTest
    @ActiveProfiles(profiles = "prod", inheritProfiles = false)
    @TestPropertySource(properties = {
            "cohobby.demo-sign-in.enabled=true",
            "cohobby.auth.jwt-secret=cohobby-test-secret-only-used-by-automated-tests"})
    class InTheProdProfile {

        @Autowired
        private MockMvc mockMvc;

        @Test
        void givesOutNoToken() throws Exception {
            mockMvc.perform(post("/dev/token"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(problem("UNAUTHENTICATED"));
        }
    }
}
