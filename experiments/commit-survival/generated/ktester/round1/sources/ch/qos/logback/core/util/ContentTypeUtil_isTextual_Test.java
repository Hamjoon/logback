package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContentTypeUtil_isTextual_Test {

    /**
     * Supplies all test cases defined in the JSON specification.
     *
     * @return a stream of arguments: (input, expectedResult, description)
     */
    private static Stream<Arguments> provideIsTextualCases() {
        return Stream.of(// Guard clause
        Arguments.of(null, false, "When the input is null the method should return false (guard clause)."), // Empty string
        Arguments.of("", false, "An empty string does not start with \"text\", so the method should return false."), // Typical textual MIME type
        Arguments.of("text/plain", true, "Typical textual MIME type; the string starts with \"text\", expecting true."), // Exact match "text"
        Arguments.of("text", true, "String exactly equal to \"text\" should also be considered textual."), // Non‑textual MIME type
        Arguments.of("application/json", false, "A non‑textual MIME type does not start with \"text\", expecting false."), // Upper‑case prefix – case‑sensitive check
        Arguments.of("TEXT/plain", false, "The check is case‑sensitive; upper‑case \"TEXT\" does not match \"text\", so false is expected."), // Starts with "text" but not a standard MIME type
        Arguments.of("textual", true, "String starts with \"text\" but is not a standard MIME type; method should still return true."), // No slash separator but prefix present
        Arguments.of("textplain", true, "No slash separator, yet the prefix \"text\" is present; should be considered textual."), // Exact "text/"
        Arguments.of("text/", true, "String exactly \"text/\" – starts with \"text\" and should return true."), // MIME type with parameters
        Arguments.of("text/plain; charset=utf-8", true, "MIME type with parameters; prefix check ignores the rest, so true."), // Shorter than \"text\"
        Arguments.of("tex", false, "String shorter than \"text\" and does not start with the full prefix; should return false."), // Leading whitespace
        Arguments.of(" text/plain", false, "Leading whitespace prevents the string from starting with \"text\"; expected false."), // Capitalised first letter
        Arguments.of("Text/plain", false, "Case‑sensitive check: capital \"T\" does not match lower‑case \"text\"."), // Embedded newline after \"text\"
        Arguments.of("text\n/plain", true, "Embedded newline after \"text\" does not affect the startsWith check; returns true."), // Non‑breaking space after \"text\"
        Arguments.of("text\u00A0/plain", true, "String contains a non‑breaking space after \"text\"; prefix still matches, so true."));
    }

    @Test
    @DisplayName("isTextual returns false for null")
    void shouldReturnFalseWhenContextIsNull() {
        assertFalse(ContentTypeUtil.isTextual(null), "Null content type should be considered non‑textual");
    }

    @Test
    @DisplayName("isTextual returns true for typical textual types")
    void shouldReturnTrueForTextualTypes() {
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/"));
        // exact match
        assertTrue(ContentTypeUtil.isTextual("text"));
    }

    @Test
    @DisplayName("isTextual returns false for non‑textual types")
    void shouldReturnFalseForNonTextualTypes() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("audio/mpeg"));
    }

    @Test
    @DisplayName("isTextual returns false for empty string")
    void shouldReturnFalseForEmptyString() {
        assertFalse(ContentTypeUtil.isTextual(""), "Empty string should not be considered textual");
    }

    @Test
    @DisplayName("isTextual is case‑sensitive and only matches lower‑case \"text\" prefix")
    void shouldRespectCaseSensitivity() {
        assertFalse(ContentTypeUtil.isTextual("Text/html"), "Prefix with capital 'T' should not be considered textual");
        assertFalse(ContentTypeUtil.isTextual("TEXT/HTML"));
    }

    /**
     * Parameterized test that validates {@link ContentTypeUtil#isTextual(String)}
     * against a comprehensive set of inputs derived from the provided JSON.
     *
     * @param contextType the MIME‑type string to evaluate
     * @param expected    the expected boolean result
     * @param description a human‑readable description of the scenario
     */
    @ParameterizedTest(name = "{index}: isTextual(''{0}'') => {1} // {2}")
    @MethodSource("provideIsTextualCases")
    void shouldMatchIsTextualBehaviour(String contextType, boolean expected, String description) {
        assertEquals(expected, ContentTypeUtil.isTextual(contextType), description);
    }
}
