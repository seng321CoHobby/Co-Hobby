package com.cohobby.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class HttpUrlValidator implements ConstraintValidator<HttpUrl, String> {

    /**
     * http(s)://, a non-empty host part, then no spaces or control characters. The same rule as
     * isWebUrl in frontend/src/pages/ProfileCreationPage.tsx; keep the two in step. A regex rather
     * than java.net.URI, which rejects working links such as IDN hosts (bücher.de) and hosts with
     * an underscore. The host part is one character followed by the rest, because two adjacent
     * loops over the same characters take quadratic time on a long link that does not match.
     */
    private static final Pattern HTTP_URL = Pattern.compile(
            "^https?://[^\\s\\p{Cntrl}/?#][^\\s\\p{Cntrl}]*$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || isHttpUrl(value);
    }

    /** True for an http or https URL with a host. Also used by the profile service. */
    public static boolean isHttpUrl(String value) {
        return value != null && HTTP_URL.matcher(value).matches();
    }
}
