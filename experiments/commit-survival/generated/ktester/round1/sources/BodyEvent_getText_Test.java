package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;

@ExtendWith(MockitoExtension.class)
class BodyEvent_getText_Test {

    @Mock
    Locator // mock used only to satisfy the constructor
    locator;

    // will be re‑created for each test case
    private BodyEvent bodyEvent;

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        bodyEvent = null;
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> nullTextProvider() {
        return Stream.of(of(null, null));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> standardWhitespaceProvider() {
        return Stream.of(of("   hello world   ", "hello world"), of("\t\n\r  mixed \t whitespace \r\n", "mixed \t whitespace"));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> alreadyTrimmedProvider() {
        return Stream.of(of("alreadyTrimmed", "alreadyTrimmed"), // internal spaces must stay intact
        of("hello   world", "hello   world"));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> emptyStringProvider() {
        return Stream.of(of("", ""));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> whitespaceOnlyProvider() {
        return Stream.of(of("   \t\n", ""));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> unicodeWhitespaceProvider() {
        String emSpace = "\u2003hello\u2003";
        return Stream.of(of(emSpace, emSpace));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> nonBreakingSpaceProvider() {
        String nbSpace = "\u00A0hello\u00A0";
        return Stream.of(of(nbSpace, nbSpace));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> controlCharactersProvider() {
        String raw = "\u0000hello\u0000";
        return Stream.of(of(raw, "hello"));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> mixedWhitespaceProvider() {
        // leading: space, tab, newline, carriage‑return; trailing: carriage‑return, newline, tab, space
        String raw = " \t\n\rhello\r\n\t ";
        return Stream.of(of(raw, "hello"));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> internalWhitespaceProvider() {
        return Stream.of(of("hello   world", "hello   world"));
    }

    @Test
    void getText_ShouldReturnNull_WhenTextIsNull() {
        // given
        bodyEvent = new BodyEvent(null, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertNull(result, "getText() should return null when the underlying text is null");
    }

    @Test
    void getText_ShouldTrimWhitespace_WhenTextContainsLeadingOrTrailingSpaces() {
        // given
        String raw = "   some text with spaces   ";
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals("some text with spaces", result, "getText() should trim leading and trailing whitespace");
    }

    @Test
    void getText_ShouldReturnSameString_WhenTextHasNoWhitespaceToTrim() {
        // given
        String raw = "exactText";
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(raw, result, "getText() should return the original string when there is nothing to trim");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=\"{0}\" → trimmed=\"{1}\"")
    @MethodSource("standardWhitespaceProvider")
    void getText_ShouldTrimLeadingAndTrailingWhitespace(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "getText() should trim leading and trailing standard whitespace");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=\"{0}\" → same=\"{1}\"")
    @MethodSource("alreadyTrimmedProvider")
    void getText_ShouldReturnSameString_WhenNoOuterWhitespace(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "getText() should return the original string when there is nothing to trim");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=\"{0}\" → expected=\"{1}\"")
    @MethodSource("emptyStringProvider")
    void getText_ShouldReturnEmptyString_WhenTextIsEmpty(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "Trimming an empty string should yield an empty string");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=\"{0}\" → expected=\"{1}\"")
    @MethodSource("whitespaceOnlyProvider")
    void getText_ShouldReturnEmptyString_WhenStringContainsOnlyWhitespace(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "A string consisting solely of whitespace should be trimmed to an empty string");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=EM_SPACE → expected=unchanged")
    @MethodSource("unicodeWhitespaceProvider")
    void getText_ShouldNotTrimUnicodeWhitespace_NotSpace(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "String.trim() does not treat EM SPACE (U+2003) as whitespace");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=NBSP → expected=unchanged")
    @MethodSource("nonBreakingSpaceProvider")
    void getText_ShouldNotTrimNonBreakingSpace(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "String.trim() does not remove non‑breaking space (U+00A0)");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=control chars → expected=\"hello\"")
    @MethodSource("controlCharactersProvider")
    void getText_ShouldTrimControlCharacters(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "String.trim() removes characters with code <= 0x20, including null (U+0000)");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=mixed whitespace → expected=\"hello\"")
    @MethodSource("mixedWhitespaceProvider")
    void getText_ShouldTrimMixedStandardWhitespace(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "All standard whitespace (space, tab, LF, CR, etc.) must be stripped from both ends");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] raw=\"{0}\" → expected=\"{1}\"")
    @MethodSource("internalWhitespaceProvider")
    void getText_ShouldPreserveInternalWhitespace(String raw, String expected) {
        // given
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, "Only outer whitespace should be removed; inner spacing must stay unchanged");
    }

    // -----------------------------------------------------------------
    @Test
    void getText_ShouldReturnNull_WhenTextIsNull_Explicit() {
        // given
        bodyEvent = new BodyEvent(null, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertNull(result, "getText() should return null when the underlying text is null");
    }

    @Test
    void getText_ShouldTrimWhitespace_WhenTextContainsLeadingOrTrailingSpaces_Explicit() {
        // given
        String raw = "   some text with spaces   ";
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals("some text with spaces", result, "getText() should trim leading and trailing whitespace");
    }

    @Test
    void getText_ShouldReturnSameString_WhenTextHasNoWhitespaceToTrim_Explicit() {
        // given
        String raw = "exactText";
        bodyEvent = new BodyEvent(raw, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(raw, result, "getText() should return the original string when there is nothing to trim");
    }
}
