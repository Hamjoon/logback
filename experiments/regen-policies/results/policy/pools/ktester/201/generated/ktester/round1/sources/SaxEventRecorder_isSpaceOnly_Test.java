package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// kept as in the template; not strictly required
@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_isSpaceOnly_Test {

    private SaxEventRecorder recorder;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Minimal Context implementation required by SaxEventRecorder
        context = new ContextBase();
        // The constructor taking a Context is the public entry point used by the
        // framework; it internally creates the ContextAwareImpl and ElementPath.
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple test
        recorder = null;
        context = null;
    }

    private static Stream<Arguments> basicWhitespaceProvider() {
        return Stream.of(// Empty string
        Arguments.of("", true), // Only ordinary spaces
        Arguments.of("   ", true), // Only tabs
        Arguments.of("\t\t", true), // Newline + carriage‑return
        Arguments.of("\n\r", true), // Mixed whitespace (space, tab, newline)
        Arguments.of(" \t\n ", true), // Non‑whitespace characters
        Arguments.of("abc", false), // Leading/trailing whitespace with text inside
        Arguments.of("  abc  ", false), // Whitespace inside the string
        Arguments.of("a b c", false));
    }

    private static Stream<Arguments> unicodeWhitespaceProvider() {
        return Stream.of(// Two non‑breaking spaces – not trimmed
        Arguments.of("\u00A0\u00A0", false), // Single non‑breaking space
        Arguments.of("\u00A0", false), // Figure space (U+2007) – not trimmed
        Arguments.of("\u2007", false), // Zero‑width space (U+200B) – not trimmed
        Arguments.of("\u200B", false), // Form‑feed characters (U+000C) – trimmed (<= 0x20)
        Arguments.of("\f\f", true), // Vertical‑tab characters (U+000B) – trimmed
        Arguments.of("\u000B\u000B", true), // Tab + non‑breaking space – tab trimmed, NBSP remains
        Arguments.of("\t\u00A0", false));
    }

    @Test
    void returnsTrueForEmptyString() {
        assertTrue(recorder.isSpaceOnly(""), "Empty string should be considered space‑only");
    }

    @Test
    void returnsTrueForOnlySpaces() {
        assertTrue(recorder.isSpaceOnly("     "), "String containing only ordinary space characters should be true");
    }

    @Test
    void returnsTrueForMixedWhitespace() {
        assertTrue(recorder.isSpaceOnly("\t \n\r  "), "String containing tabs, newlines, carriage returns and spaces should be true");
    }

    @Test
    void returnsFalseWhenNonWhitespacePresent() {
        assertFalse(recorder.isSpaceOnly(" a "), "String with a non‑space character should be false");
        assertFalse(recorder.isSpaceOnly("x"), "Single non‑space character should be false");
        // non‑breaking space is not trimmed
        assertFalse(// non‑breaking space is not trimmed
        recorder.isSpaceOnly(" \u00A0 "), "String with a non‑breaking space should be false");
    }

    @Test
    void returnsFalseForWhitespaceFollowedByText() {
        assertFalse(recorder.isSpaceOnly("   abc"), "Leading whitespace followed by text should be false");
    }

    @Test
    void returnsFalseForTextFollowedByWhitespace() {
        assertFalse(recorder.isSpaceOnly("abc   "), "Trailing whitespace after text should be false");
    }

    @Test
    void charactersIgnoresSpaceOnlyWhenPreviousEventNotBodyEvent() {
        // Simulate a situation where the last event is NOT a BodyEvent.
        // The recorder starts with an empty event list, so getLastEvent() returns null.
        // Calling characters with a space‑only string must NOT create a new BodyEvent.
        recorder.characters("   ".toCharArray(), 0, 3);
        assertTrue(recorder.getSaxEventList().isEmpty(), "Space‑only characters should be ignored when there is no preceding BodyEvent");
    }

    @Test
    void charactersAppendsWhenPreviousEventIsBodyEventAndNotSpaceOnly() {
        // First, add a BodyEvent manually by feeding non‑space characters.
        recorder.characters("text".toCharArray(), 0, 4);
        // At this point a BodyEvent should have been created.
        assertFalse(recorder.getSaxEventList().isEmpty(), "A BodyEvent should have been created for non‑space characters");
        // Now feed additional non‑space characters; they should be appended to the same BodyEvent.
        recorder.characters("more".toCharArray(), 0, 4);
        assertEquals(1, recorder.getSaxEventList().size(), "Only one BodyEvent should exist after appending more text");
        BodyEvent be = (BodyEvent) recorder.getSaxEventList().get(0);
        assertEquals("textmore", be.getText(), "BodyEvent text should be concatenated correctly");
    }

    /**
     * Covers the JSON group "SaxEventRecorder.isSpaceOnly(String) - basic whitespace detection".
     */
    @ParameterizedTest(name = "[{index}] isSpaceOnly({0}) → {1}")
    @MethodSource("basicWhitespaceProvider")
    void basicWhitespaceDetection(String input, boolean expected) {
        assertEquals(expected, recorder.isSpaceOnly(input), () -> "Unexpected result for input: [" + input + "]");
    }

    /**
     * Verifies that passing {@code null} triggers a {@link NullPointerException}
     * because the implementation calls {@code bodyStr.trim()} without a null‑check.
     */
    @Test
    void nullInputThrowsNPE() {
        assertThrows(NullPointerException.class, () -> recorder.isSpaceOnly(null), "Calling isSpaceOnly(null) should throw NullPointerException");
    }

    /**
     * Covers the JSON group "SaxEventRecorder.isSpaceOnly(String) - Unicode and extended whitespace handling".
     */
    @ParameterizedTest(name = "[{index}] isSpaceOnly({0}) → {1}")
    @MethodSource("unicodeWhitespaceProvider")
    void unicodeAndExtendedWhitespace(String input, boolean expected) {
        assertEquals(expected, recorder.isSpaceOnly(input), () -> "Unexpected result for Unicode input: [" + input + "]");
    }
}
