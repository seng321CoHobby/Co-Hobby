package com.cohobby.support;

import com.cohobby.config.JwtConfig;
import com.cohobby.config.SecurityConfig;
import com.cohobby.error.ProblemWriter;
import com.cohobby.service.AccessTokenService;
import com.cohobby.service.DevTokenService;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * Web slice with every controller, the real security configuration and the token services, for
 * tests of rules that hold for the whole API. All other services and UserRepository are Mockito
 * mocks (see {@link MockServices}), so a new controller needs no change here and no database is used.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@WebMvcTest
@Import({SecurityConfig.class, JwtConfig.class, AccessTokenService.class, DevTokenService.class,
        ProblemWriter.class, MockServices.class})
@ActiveProfiles("test")
public @interface AllControllersWebMvcTest {
}
