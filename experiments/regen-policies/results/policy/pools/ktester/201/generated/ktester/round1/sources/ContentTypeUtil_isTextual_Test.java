package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContentTypeUtil_isTextual_Test {

    /**
     * Supplies all test scenarios for {@link #testIsTextual(String, boolean, String)}.
     *
     * @return a stream of arguments: (contextType, expectedResult, description)
     */
    private static Stream<Arguments> provideIsTextualCases() {
        return Stream.of(// Null input – should be treated as non‑textual.
        Arguments.of(null, false, "Null input should be treated as non‑textual and return false."), // Empty string – does not start with "text".
        Arguments.of("", false, "Empty string does not start with \"text\"; expect false."), // Exact "text" – positive case.
        Arguments.of("text", true, "Exact match of the prefix \"text\" should return true."), // Typical textual MIME type.
        Arguments.of("text/plain", true, "Typical textual MIME type; starts with \"text\" and should return true."), // Textual content type with parameters.
        Arguments.of("text/html; charset=UTF-8", true, "Textual content type with parameters; still starts with \"text\"."), // String that begins with "text" but is not a valid MIME type.
        Arguments.of("textual", true, "String that begins with the characters \"text\" even though it is not a valid MIME type; method only checks prefix."), // No separator after "text".
        Arguments.of("textplain", true, "No separator after \"text\" but still starts with the prefix; should return true."), // Leading whitespace prevents the prefix match.
        Arguments.of(" application/text", false, "Leading whitespace prevents the string from starting with \"text\"; expect false."), // Upper‑case prefix – case‑sensitive check.
        Arguments.of("TEXT/html", false, "Case‑sensitive check; uppercase \"TEXT\" does not match lower‑case \"text\"."), // Non‑textual MIME type.
        Arguments.of("application/json", false, "Non‑textual MIME type; does not start with \"text\"."), // Repeated positive case to verify deterministic behaviour.
        Arguments.of("text", true, "Repeated case to verify deterministic behavior (idempotent)."), // Baseline positive case for sanity check.
        Arguments.of("text", true, "Baseline positive case for sanity check."));
    }

    @Test
    void shouldReturnTrueWhenContentTypeStartsWithText() {
        // given
        String contentType = "text/html";
        // when
        boolean result = ContentTypeUtil.isTextual(contentType);
        // then
        assertTrue(result, "Content type starting with \"text\" should be considered textual");
    }

    @Test
    void shouldReturnTrueWhenContentTypeIsExactlyText() {
        // given
        String contentType = "text";
        // when
        boolean result = ContentTypeUtil.isTextual(contentType);
        // then
        assertTrue(result, "Exact \"text\" content type should be considered textual");
    }

    @Test
    void shouldReturnFalseWhenContentTypeIsNull() {
        // given
        String contentType = null;
        // when
        boolean result = ContentTypeUtil.isTextual(contentType);
        // then
        assertFalse(result, "Null content type must be treated as non‑textual");
    }

    @Test
    void shouldReturnFalseWhenContentTypeDoesNotStartWithText() {
        // given
        String contentType = "application/json";
        // when
        boolean result = ContentTypeUtil.isTextual(contentType);
        // then
        assertFalse(result, "Content type not starting with \"text\" should be non‑textual");
    }

    @Test
    void shouldReturnFalseWhenContentTypeStartsWithTextButDifferentCase() {
        // given
        String contentType = "Text/plain";
        // when
        boolean result = ContentTypeUtil.isTextual(contentType);
        // then
        assertFalse(result, "startsWith is case‑sensitive; \"Text\" should not be considered textual");
    }

    @Test
    void shouldReturnTrueWhenContentTypeStartsWithTextAndHasNoSubtype() {
        // given
        String contentType = "text/";
        // when
        boolean result = ContentTypeUtil.isTextual(contentType);
        // then
        assertTrue(result, "Even without a subtype, a content type starting with \"text\" is textual");
    }

    /**
     * Parameterized test that iterates over every scenario described in the
     * JSON test case list. The {@code name} attribute of {@code @ParameterizedTest}
     * prints the description of each case, making the test report easy to read.
     *
     * @param contextType the MIME‑type string supplied to {@code isTextual}
     * @param expected    the expected boolean result
     * @param description a short, human‑readable explanation of the case
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideIsTextualCases")
    void testIsTextual(String contextType, boolean expected, String description) {
        // when
        boolean actual = ContentTypeUtil.isTextual(contextType);
        // then
        assertEquals(expected, actual, () -> String.format("Failed case: %s – input: <%s>", description, contextType));
    }
}