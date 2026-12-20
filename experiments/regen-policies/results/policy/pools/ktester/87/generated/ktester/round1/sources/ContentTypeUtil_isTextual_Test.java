package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContentTypeUtil_isTextual_Test {

    private static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(// Null guard branch
        Arguments.of(null, false), // Empty string does not start with "text"
        Arguments.of("", false));
    }

    private static Stream<Arguments> typicalTextualProvider() {
        return Stream.of(// Standard textual MIME type
        Arguments.of("text/plain", true), // Textual MIME type with parameters
        Arguments.of("text/html; charset=UTF-8", true), // Exact string "text"
        Arguments.of("text", true), // Any string that begins with the literal prefix "text"
        Arguments.of("textual", true), // Trailing whitespace should not affect the prefix check
        Arguments.of("text/plain ", true));
    }

    private static Stream<Arguments> nonTextualProvider() {
        return Stream.of(Arguments.of("application/json", false), Arguments.of("image/png", false), Arguments.of("application/octet-stream", false), Arguments.of("multipart/form-data", false), // Subtype contains the word "text" but does not start with it
        Arguments.of("application/text", false), Arguments.of("application/textual", false));
    }

    private static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(// Method is case‑sensitive; capital "T" prevents a match
        Arguments.of("Text/plain", false), // Leading whitespace breaks the startsWith check
        Arguments.of(" TEXT/plain", false), // Tab character at the start prevents the string from starting with "text"
        Arguments.of("\ttext/plain", false), // Leading whitespace (space) before the prefix – also false
        Arguments.of(" text/html", false));
    }

    @Test
    @DisplayName("Null content type should be considered non‑textual")
    void nullContentType() {
        assertFalse(ContentTypeUtil.isTextual(null), "isTextual(null) must return false");
    }

    @Test
    @DisplayName("Content type starting with \"text\" is textual")
    void textualContentTypes() {
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text/"));
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/xml;charset=UTF-8"));
    }

    @Test
    @DisplayName("Non‑textual content types should return false")
    void nonTextualContentTypes() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("application/octet-stream"));
        assertFalse(ContentTypeUtil.isTextual("multipart/form-data"));
    }

    @Test
    @DisplayName("Content type with leading whitespace is not textual")
    void leadingWhitespace() {
        assertFalse(ContentTypeUtil.isTextual(" text/html"));
    }

    @Test
    @DisplayName("Empty string is not textual")
    void emptyString() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    /* -------------------------------------------------------------
     *  Group 1: Null and Empty Input
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] contextType={0} → expected={1}")
    @MethodSource("nullAndEmptyProvider")
    @DisplayName("Null and Empty Input")
    void nullAndEmptyInput(String contextType, boolean expected) {
        // Act
        boolean actual = ContentTypeUtil.isTextual(contextType);
        // Assert
        assertEquals(expected, actual, () -> "isTextual(" + String.valueOf(contextType) + ") should be " + expected);
    }

    /* -------------------------------------------------------------
     *  Group 2: Typical Textual Types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] contextType={0} → expected={1}")
    @MethodSource("typicalTextualProvider")
    @DisplayName("Typical Textual Types")
    void typicalTextualTypes(String contextType, boolean expected) {
        boolean actual = ContentTypeUtil.isTextual(contextType);
        assertEquals(expected, actual, () -> "isTextual(\"" + contextType + "\") should be " + expected);
    }

    /* -------------------------------------------------------------
     *  Group 3: Non‑Textual Types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] contextType={0} → expected={1}")
    @MethodSource("nonTextualProvider")
    @DisplayName("Non‑Textual Types")
    void nonTextualTypes(String contextType, boolean expected) {
        boolean actual = ContentTypeUtil.isTextual(contextType);
        assertEquals(expected, actual, () -> "isTextual(\"" + contextType + "\") should be " + expected);
    }

    /* -------------------------------------------------------------
     *  Group 4: Case Sensitivity and Whitespace
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] contextType={0} → expected={1}")
    @MethodSource("caseSensitivityProvider")
    @DisplayName("Case Sensitivity and Whitespace")
    void caseSensitivityAndWhitespace(String contextType, boolean expected) {
        boolean actual = ContentTypeUtil.isTextual(contextType);
        assertEquals(expected, actual, () -> "isTextual(\"" + contextType + "\") should be " + expected);
    }
}
