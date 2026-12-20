package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class PatternLayoutEncoderBase_setPattern_Test {

    /**
     * Instance of the class under test.
     */
    private PatternLayoutEncoderBase<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // The class has a default constructor (inherited from LayoutWrappingEncoder).
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger test suites.
        encoder = null;
    }

    /**
     * Supplies diverse pattern values for the parameterized test.
     */
    static Stream<String> patternProvider() {
        return Stream.of(// simple pattern
        "%msg%n", // pattern with date and level
        "%d{yyyy-MM-dd} %level", // empty string
        "", // null value
        null);
    }

    @Test
    @DisplayName("setPattern stores the supplied pattern")
    void setPatternStoresValue() {
        // given
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        // when
        encoder.setPattern(expectedPattern);
        // then
        assertEquals(expectedPattern, encoder.getPattern(), "The pattern returned by getPattern() should match the value supplied to setPattern()");
    }

    @Test
    @DisplayName("setPattern accepts an empty string")
    void setPatternAcceptsEmptyString() {
        // given
        String expectedPattern = "";
        // when
        encoder.setPattern(expectedPattern);
        // then
        assertEquals(expectedPattern, encoder.getPattern(), "An empty string should be stored unchanged");
    }

    @Test
    @DisplayName("setPattern accepts null")
    void setPatternAcceptsNull() {
        // given
        String expectedPattern = null;
        // when
        encoder.setPattern(expectedPattern);
        // then
        assertNull(encoder.getPattern(), "When null is supplied, getPattern() should return null");
    }

    /**
     * Parameterized test that covers a variety of pattern inputs, including
     * normal patterns, empty strings and {@code null}.  This reduces duplication
     * while ensuring the same assertions are applied to each case.
     */
    @ParameterizedTest(name = "setPattern with pattern: \"{0}\"")
    @MethodSource("patternProvider")
    @DisplayName("setPattern works for multiple input variations")
    void setPatternParameterized(String inputPattern) {
        // when
        encoder.setPattern(inputPattern);
        // then
        assertEquals(inputPattern, encoder.getPattern(), "getPattern() should return exactly the value passed to setPattern()");
    }

    @Test
    @DisplayName("subsequent calls to setPattern replace the previous value")
    void setPatternReplacesPreviousValue() {
        // first pattern
        String first = "%msg%n";
        encoder.setPattern(first);
        assertEquals(first, encoder.getPattern(), "First pattern should be stored correctly");
        // second pattern
        String second = "%d{HH:mm:ss} %-5level %logger - %msg%n";
        encoder.setPattern(second);
        assertEquals(second, encoder.getPattern(), "Second pattern should replace the first one");
    }

    @Test
    @DisplayName("setPattern does not affect outputPatternAsHeader flag")
    void setPatternDoesNotAffectHeaderFlag() {
        // default flag value is false
        assertFalse(encoder.isOutputPatternAsHeader(), "Default outputPatternAsHeader should be false");
        // change the flag to true
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Flag should be true after explicit set");
        // now call setPattern and verify the flag remains unchanged
        encoder.setPattern("%msg%n");
        assertTrue(encoder.isOutputPatternAsHeader(), "Calling setPattern must not modify outputPatternAsHeader flag");
    }
}
