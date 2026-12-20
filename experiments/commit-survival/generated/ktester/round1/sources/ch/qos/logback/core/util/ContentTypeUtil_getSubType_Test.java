package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ContentTypeUtil_getSubType_Test {

    /**
     * Provides all test cases for {@link ContentTypeUtil#getSubType(String)}.
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the input {@code contextType}</li>
     *   <li>the expected sub‑type (may be {@code null})</li>
     *   <li>a human‑readable description (used as the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> getSubTypeCases() {
        return Stream.of(// Null input
        Arguments.of(null, null, "When the input is null, the method should return null."), // Empty string – no '/' present
        Arguments.of("", null, "Empty string contains no '/', so the method should return null."), // No slash at all
        Arguments.of("applicationjson", null, "String without any '/' should result in null."), // Leading slash
        Arguments.of("/json", "json", "Slash at the beginning; the subtype is everything after the first '/' (\"json\")."), // Trailing slash
        Arguments.of("application/", null, "Slash at the end means there is no subtype after '/', so null is returned."), // Normal MIME type
        Arguments.of("application/json", "json", "Typical MIME type; returns the part after the slash."), // Multiple slashes – only first matters
        Arguments.of("a/b/c", "b/c", "Multiple slashes – only the first slash is considered; the substring after it is \"b/c\"."), // Only a slash
        Arguments.of("/", null, "String consisting of only a slash; there is no characters after it, so null is returned."), // Whitespace around the type (preserved after the slash)
        Arguments.of(" text/plain ", "plain ", "Whitespace around the type is preserved; method returns substring after first '/', which includes trailing space."), // MIME type with parameters
        Arguments.of("image/jpeg; charset=UTF-8", "jpeg; charset=UTF-8", "MIME type with parameters; everything after the first '/' is returned unchanged."));
    }

    @Test
    @DisplayName("When context type is null, getSubType should return null")
    void shouldReturnNullWhenContextIsNull() {
        // given
        String contextType = null;
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertNull(subType, "Sub‑type of a null context must be null");
    }

    @Test
    @DisplayName("When context type does not contain '/', getSubType should return null")
    void shouldReturnNullWhenNoSlashPresent() {
        // given
        String contextType = "textplain";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertNull(subType, "Sub‑type should be null when '/' is absent");
    }

    @Test
    @DisplayName("When slash is the last character, getSubType should return null")
    void shouldReturnNullWhenSlashIsLastCharacter() {
        // given
        String contextType = "text/";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertNull(subType, "Sub‑type should be null when there is no content after '/'");
    }

    @Test
    @DisplayName("Valid content type should return the part after '/'")
    void shouldReturnCorrectSubTypeForValidContentType() {
        // given
        String contextType = "application/json";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertEquals("json", subType, "Sub‑type should be the string after '/'");
    }

    @Test
    @DisplayName("Content type starting with '/' should return the rest")
    void shouldHandleLeadingSlash() {
        // given
        String contextType = "/xml";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertEquals("xml", subType, "Sub‑type should be the string after the leading '/'");
    }

    @Test
    @DisplayName("When multiple '/' are present, only the first one is considered")
    void shouldReturnSubstringAfterFirstSlashOnly() {
        // given
        String contextType = "application/vnd.api+json";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertEquals("vnd.api+json", subType, "Sub‑type should be everything after the first '/'");
    }

    @Test
    @DisplayName("Whitespace around the context type is preserved in the sub‑type")
    void shouldPreserveWhitespaceInSubType() {
        // given
        String contextType = "text/  html  ";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertEquals("  html  ", subType, "Sub‑type should retain leading/trailing whitespace after '/'");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("getSubTypeCases")
    @DisplayName("Parameterized tests for ContentTypeUtil.getSubType")
    void shouldReturnExpectedSubType(String contextType, String expected, String _description) {
        // when
        String actual = ContentTypeUtil.getSubType(contextType);
        // then
        assertEquals(expected, actual, () -> "For input \"" + contextType + "\" expected sub‑type \"" + expected + "\" but got \"" + actual + "\"");
    }
}