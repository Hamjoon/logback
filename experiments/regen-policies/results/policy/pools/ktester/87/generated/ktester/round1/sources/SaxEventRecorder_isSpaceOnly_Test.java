package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@org.junit.jupiter.api.extension.ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class SaxEventRecorder_isSpaceOnly_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh Context and SaxEventRecorder instance
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        recorder = null;
        context = null;
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * <ul>
     *   <li>Empty string, only spaces, tabs, newlines, mixed whitespace → {@code true}</li>
     *   <li>Any visible character (including non‑breaking space) → {@code false}</li>
     *   <li>Very long space‑only string → {@code true}</li>
     * </ul>
     */
    private static Stream<Arguments> provideIsSpaceOnlyCases() {
        return Stream.of(// true cases
        Arguments.of("", true), Arguments.of("   ", true), Arguments.of("\t\t\t", true), Arguments.of("\n\r", true), Arguments.of(" \t \n ", true), // false cases
        Arguments.of("a", false), Arguments.of(" a ", false), // non‑breaking space is NOT trimmed
        Arguments.of("\u00A0", false), // very long space‑only string (10 000 spaces)
        Arguments.of("".concat(" ".repeat(10_000)), true));
    }

    /**
     * Helper that makes whitespace characters visible in assertion messages.
     */
    private static String escapeVisible(String s) {
        return s.replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r").replace(" ", // underscore as placeholder for ordinary space
        "_");
    }

    @Test
    void shouldReturnTrueWhenStringContainsOnlyWhitespace() {
        // Empty string
        assertTrue(recorder.isSpaceOnly(""));
        // Spaces only
        assertTrue(recorder.isSpaceOnly("   "));
        // Tabs, newlines and carriage returns
        assertTrue(recorder.isSpaceOnly("\t\n\r"));
        assertTrue(recorder.isSpaceOnly(" \t \n "));
        // Mixed whitespace characters, including an em‑space (U+2003)
        assertTrue(recorder.isSpaceOnly("\n\r\t  \u2003"));
    }

    @Test
    void shouldReturnFalseWhenStringContainsNonWhitespaceCharacters() {
        // Single non‑space character
        assertFalse(recorder.isSpaceOnly("a"));
        assertFalse(recorder.isSpaceOnly("x"));
        // Whitespace surrounding a character
        assertFalse(recorder.isSpaceOnly(" a "));
        assertFalse(recorder.isSpaceOnly("\t\nb\r "));
        // Multiple characters
        assertFalse(recorder.isSpaceOnly("hello world"));
        assertFalse(recorder.isSpaceOnly("  123  "));
    }

    @Test
    void shouldTreatStringWithOnlySpacesAfterTrimAsEmpty() {
        // The method trims before checking length, so leading/trailing spaces are ignored
        assertTrue(recorder.isSpaceOnly("   "));
        assertTrue(recorder.isSpaceOnly("\t   \n"));
    }

    @Test
    void shouldNotThrowExceptionForTypicalInputs() {
        // Verify that typical calls do not raise unexpected exceptions
        assertDoesNotThrow(() -> recorder.isSpaceOnly("   "));
        assertDoesNotThrow(() -> recorder.isSpaceOnly("text"));
        assertDoesNotThrow(() -> recorder.isSpaceOnly(""));
    }

    /* -------------------------------------------------------------
     * Parameterized test covering the majority of JSON‑driven cases.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] isSpaceOnly({0}) → {1}")
    @MethodSource("provideIsSpaceOnlyCases")
    void testIsSpaceOnly(String input, boolean expected) {
        // Act
        boolean result = recorder.isSpaceOnly(input);
        // Assert
        assertEquals(expected, result, () -> "isSpaceOnly(\"" + escapeVisible(input) + "\") should be " + expected);
    }

    /* -------------------------------------------------------------
     * Dedicated test for the null‑input contract.
     * ------------------------------------------------------------- */
    @Test
    void shouldThrowNpeWhenInputIsNull() {
        assertThrows(NullPointerException.class, () -> recorder.isSpaceOnly(null), "Calling isSpaceOnly(null) must throw NullPointerException");
    }
}
