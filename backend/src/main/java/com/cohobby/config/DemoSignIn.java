package com.cohobby.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;

/**
 * Marks the beans of the demo sign-in, which gives out tokens without a password (DD-03). They exist
 * only in the {@code demo} and {@code test} profiles, and only while COHOBBY_DEMO_SIGN_IN_ENABLED is
 * {@code true}; it is off by default.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Profile({"demo", "test"})
@ConditionalOnProperty("cohobby.demo-sign-in.enabled")
public @interface DemoSignIn {
}
