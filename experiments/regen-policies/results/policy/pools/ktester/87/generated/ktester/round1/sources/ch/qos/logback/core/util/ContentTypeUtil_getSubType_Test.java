package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class ContentTypeUtil_getSubType_Test {

    /**
     * Provides test data for the "null input" group.
     */
    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, null, "When contextType is null, the method should return null."));
    }

    /**
     * Provides test data for the "no slash present" group.
     */
    private static Stream<Arguments> noSlashProvider() {
        return Stream.of(Arguments.of("textplain", null, "String without a '/' character should cause the method to return null."), Arguments.of("", null, "Empty string has no '/', therefore the method should return null."));
    }

    /**
     * Provides test data for the "slash at the end" group.
     */
    private static Stream<Arguments> slashAtEndProvider() {
        return Stream.of(Arguments.of("application/", null, "Slash is the last character, so there is no subtype; method should return null."), Arguments.of("/", null, "String consists only of '/', no subtype exists; method should return null."));
    }

    /**
     * Provides test data for the "valid subtype extraction" group.
     */
    private static Stream<Arguments> validExtractionProvider() {
        return Stream.of(Arguments.of("text/html", "html", "Typical MIME type, returns the substring after the first '/'."), Arguments.of("application/json", "json", "Another typical MIME type, returns the part after '/'."), Arguments.of("/json", "json", "String starts with '/', the method should return everything after it."), Arguments.of("image/jpeg; charset=UTF-8", "jpeg; charset=UTF-8", "Slash present; method returns everything after the first '/', including any parameters."));
    }

    /**
     * Provides test data for the "multiple slashes" group.
     */
    private static Stream<Arguments> multipleSlashesProvider() {
        return Stream.of(Arguments.of("type/sub/type2", "sub/type2", "String contains more than one '/' character; method should return everything after the first slash."), Arguments.of("type//sub", "/sub", "Two consecutive slashes; the substring after the first slash starts with a slash, which should be returned as‑is."), Arguments.of("/sub/type", "sub/type", "String starts with a slash and contains another slash later; method returns the part after the first slash, including the second slash."));
    }

    /**
     * Provides test data for the "single‑character subtype" group.
     */
    private static Stream<Arguments> singleCharProvider() {
        return Stream.of(Arguments.of("a/b", "b", "Subtype consists of a single character; method should correctly return that character."));
    }

    /**
     * Provides test data for the "whitespace handling" group.
     */
    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("text/ html", " html", "Whitespace after the slash is part of the subtype; method returns it unchanged."), Arguments.of("text/html ", "html ", "Trailing whitespace after the subtype is preserved in the returned string."), Arguments.of("  application/json", "json", "Leading spaces before the type do not affect slash detection; method returns the substring after the first slash."));
    }

    /**
     * Provides test data for the "Unicode and special characters" group.
     */
    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("text/πñß", "πñß", "Subtype contains Unicode characters; method should return them unchanged."), Arguments.of("application/😀", "😀", "Subtype is an emoji (surrogate pair); method should correctly return the emoji string."));
    }

    /**
     * Provides test data for the "slash at second‑last position" group.
     */
    private static Stream<Arguments> slashSecondLastProvider() {
        return Stream.of(Arguments.of("abc/d", "d", "Slash is the second‑last character; method returns the single character after it."));
    }

    @Test
    @DisplayName("getSubType returns null for null input")
    void shouldReturnNullWhenContextIsNull() {
        // given
        String contextType = null;
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertNull(subType, "Sub‑type should be null when the context type is null");
    }

    @Test
    @DisplayName("getSubType returns null when no '/' is present")
    void shouldReturnNullWhenNoSlashPresent() {
        // given
        String contextType = "texthtml";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertNull(subType, "Sub‑type should be null when the context type does not contain '/'");
    }

    @Test
    @DisplayName("getSubType returns null for empty subtype (trailing slash)")
    void shouldReturnNullWhenSubtypeIsEmpty() {
        // given
        String contextType = "text/";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertNull(subType, "Sub‑type should be null when there is nothing after '/'");
    }

    @Test
    @DisplayName("getSubType extracts subtype correctly for a normal content type")
    void shouldExtractSubtypeWhenPresent() {
        // given
        String contextType = "application/json";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        assertEquals("json", subType, "Sub‑type should be the string after the first '/'");
    }

    @Test
    @DisplayName("getSubType extracts subtype up to the end of string when multiple '/' exist")
    void shouldExtractSubtypeUpToFirstSlashOnly() {
        // given
        String contextType = "image/svg+xml";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        // The method stops at the first '/', so we expect "svg+xml"
        assertEquals("svg+xml", subType);
    }

    @Test
    @DisplayName("getSubType handles whitespace around the content type")
    void shouldHandleWhitespaceGracefully() {
        // given
        String contextType = "  text/plain  ";
        // when
        String subType = ContentTypeUtil.getSubType(contextType);
        // then
        // Whitespace is treated as part of the string; the method does not trim.
        // The first '/' is after "text", so we expect "plain  " (including trailing spaces)
        assertEquals("plain  ", subType);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nullInputProvider")
    void getSubType_nullInput(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("noSlashProvider")
    void getSubType_noSlash(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("slashAtEndProvider")
    void getSubType_slashAtEnd(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validExtractionProvider")
    void getSubType_validExtraction(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("multipleSlashesProvider")
    void getSubType_multipleSlashes(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("singleCharProvider")
    void getSubType_singleChar(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("whitespaceProvider")
    void getSubType_whitespace(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unicodeProvider")
    void getSubType_unicode(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("slashSecondLastProvider")
    void getSubType_slashSecondLast(String input, String expected, String description) {
        assertEquals(expected, ContentTypeUtil.getSubType(input), description);
    }
}
