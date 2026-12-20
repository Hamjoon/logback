package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setPattern_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private PatternLayoutEncoderBase<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // The class is not abstract; a plain instance is sufficient.
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset reference to help GC and avoid accidental reuse.
        encoder = null;
    }

    static Stream<Arguments> basicPatternProvider() {
        return Stream.of(Arguments.of("Hello %msg"));
    }

    static Stream<Arguments> nullPatternProvider() {
        return Stream.of(Arguments.of((String) null));
    }

    static Stream<Arguments> emptyStringProvider() {
        return Stream.of(Arguments.of(""));
    }

    static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("   \t\n"));
    }

    @Test
    @DisplayName("setPattern stores the supplied string in the pattern field")
    void setPattern_storesValue() {
        // GIVEN
        String expected = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        // WHEN
        encoder.setPattern(expected);
        // THEN
        // The field is package‑private, so we can read it directly from the test class.
        assertEquals(expected, encoder.pattern, "The pattern field should contain the value passed to setPattern");
    }

    @Test
    @DisplayName("setPattern followed by getPattern returns the same value")
    void setPattern_thenGetPattern_returnsSameValue() {
        // GIVEN
        String expected = "%msg%n";
        // WHEN
        encoder.setPattern(expected);
        String actual = encoder.getPattern();
        // THEN
        assertEquals(expected, actual, "getPattern() should return the value previously set via setPattern()");
    }

    @Test
    @DisplayName("setPattern accepts null without throwing")
    void setPattern_acceptsNull() {
        // GIVEN
        String expected = null;
        // WHEN
        encoder.setPattern(expected);
        // THEN
        assertNull(encoder.pattern, "The pattern field should be null after setting null");
        assertNull(encoder.getPattern(), "getPattern() should return null after setting null");
    }

    /**
     * Simple non‑empty pattern (group: setPattern_basic).
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("basicPatternProvider")
    @DisplayName("setPattern stores and returns a typical non‑empty pattern")
    void setPattern_basic(String pattern) {
        // WHEN
        encoder.setPattern(pattern);
        // THEN
        assertEquals(pattern, encoder.getPattern(), "getPattern() must return the exact pattern that was set");
    }

    /**
     * Null pattern (group: setPattern_null) – already covered by a dedicated test,
     * but kept here for completeness with the parameterised style.
     */
    @ParameterizedTest(name = "[{index}] pattern=null")
    @MethodSource("nullPatternProvider")
    @DisplayName("setPattern with null clears the pattern")
    void setPattern_null(String pattern) {
        // WHEN
        encoder.setPattern(pattern);
        // THEN
        assertNull(encoder.getPattern(), "After setting null, getPattern() must return null");
    }

    /**
     * Empty string pattern (group: setPattern_emptyString).
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("emptyStringProvider")
    @DisplayName("setPattern accepts an empty string")
    void setPattern_emptyString(String pattern) {
        // WHEN
        encoder.setPattern(pattern);
        // THEN
        assertEquals("", encoder.getPattern(), "Empty string should be stored and returned unchanged");
    }

    /**
     * Whitespace‑only pattern (group: setPattern_whitespaceOnly).
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("whitespaceProvider")
    @DisplayName("setPattern preserves whitespace‑only patterns")
    void setPattern_whitespaceOnly(String pattern) {
        // WHEN
        encoder.setPattern(pattern);
        // THEN
        assertEquals(pattern, encoder.getPattern(), "Whitespace characters must be preserved exactly");
    }

    /**
     * Very long pattern (group: setPattern_veryLongString).
     */
    @Test
    @DisplayName("setPattern handles a very long pattern (10 000 characters)")
    void setPattern_veryLongString() {
        // GIVEN
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('A');
        }
        String veryLong = sb.toString();
        // WHEN
        encoder.setPattern(veryLong);
        // THEN
        assertEquals(10_000, encoder.getPattern().length(), "The stored pattern should have length 10 000");
        assertEquals(veryLong, encoder.getPattern(), "The stored pattern must be exactly the string that was supplied");
    }

    /**
     * Multiple successive calls (group: setPattern_multipleCalls).
     */
    @Test
    @DisplayName("setPattern overwrites previous value when called multiple times")
    void setPattern_multipleCalls() {
        // GIVEN
        String first = "firstPattern";
        String second = "secondPattern";
        // WHEN
        encoder.setPattern(first);
        encoder.setPattern(second);
        // THEN
        assertEquals(second, encoder.getPattern(), "The last call to setPattern should win");
    }

    /**
     * Verify that setting the pattern does not affect other boolean properties
     * (group: setPattern_doesNotAffectOtherProperties).
     */
    @Test
    @DisplayName("setPattern does not change header‑related flags")
    void setPattern_doesNotAffectOtherProperties() {
        // Preconditions – the defaults are false.
        assertFalse(encoder.isOutputPatternAsHeader(), "Default for outputPatternAsHeader must be false");
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Default for outputPatternAsPresentationHeader must be false");
        // WHEN
        encoder.setPattern("%d %msg");
        // THEN – flags must stay unchanged.
        assertFalse(encoder.isOutputPatternAsHeader(), "Setting pattern must not toggle outputPatternAsHeader");
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Setting pattern must not toggle outputPatternAsPresentationHeader");
    }
}