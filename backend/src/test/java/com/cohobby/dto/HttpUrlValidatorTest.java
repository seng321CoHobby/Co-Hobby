package com.cohobby.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** The media link rule of NewProfile.mediaUrls: a full http or https URL with a host. */
class HttpUrlValidatorTest {

    private final HttpUrlValidator validator = new HttpUrlValidator();

    @ParameterizedTest
    @ValueSource(strings = {
            "https://example.com",
            "http://example.com/demo.mp4",
            "HTTPS://EXAMPLE.COM/Demo",
            "https://www.youtube.com/watch?v=abc_DEF&t=42#comments",
            "http://localhost:8080/demo",
            "https://192.168.1.10/demo",
            "https://xn--mller-kva.de/demo",
            "https://example.com/%C5%9Fark%C4%B1",
            "https://bücher.de/portfolio",
            "https://my_band.example.com/",
            // Only the scheme and host are checked, not the encoding of the path.
            "https://example.com/%zz"
    })
    void acceptsFullHttpUrls(String url) {
        assertThat(HttpUrlValidator.isHttpUrl(url)).isTrue();
        assertThat(validator.isValid(url, null)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "example.com/demo",
            "www.example.com",
            "ftp://example.com/demo",
            "javascript:alert(1)",
            "mailto:alex@example.com",
            "https:demo",
            "https:/example.com",
            "https:///demo",
            "https://example.com/a b",
            " https://example.com/demo",
            "https://example.com/demo\n",
            "https://?q=1",
            "https://#top"
    })
    void rejectsEverythingElse(String url) {
        assertThat(HttpUrlValidator.isHttpUrl(url)).isFalse();
    }

    @Test
    void leavesNullToNotNull() {
        // A null list item is reported once, by @NotNull, not twice.
        assertThat(validator.isValid(null, null)).isTrue();
    }
}
