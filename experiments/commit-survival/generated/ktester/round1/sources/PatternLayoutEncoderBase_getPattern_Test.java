package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class PatternLayoutEncoderBase_getPattern_Test {

    /**
     * Instance under test.
     */
    private PatternLayoutEncoderBase<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        encoder = null;
    }

    private static Stream<Arguments> patternRetrievalProvider() {
        return Stream.of(// No pattern set – we simulate this by not calling setPattern at all.
        // The test framework creates a fresh encoder, so passing null means
        // "do not set anything". Expected result is null.
        Arguments.of("When a new instance is created and no pattern is set, getPattern() returns null", null, null), // Normal pattern string
        Arguments.of("After setPattern(\"%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n\")", "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n", "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"), // Explicit null via setter
        Arguments.of("Calling setPattern(null) stores null", null, null));
    }

    private static Stream<Arguments> patternOverwriteProvider() {
        return Stream.of(Arguments.of("Calling setPattern(\"firstPattern\") then setPattern(\"secondPattern\") should keep the last value", "firstPattern", "secondPattern", "secondPattern"), Arguments.of("Setting the same pattern twice should leave the stored value unchanged", "samePattern", "samePattern", "samePattern"));
    }

    private static Stream<Arguments> patternEdgeCasesProvider() {
        return Stream.of(Arguments.of("Empty string is a valid pattern", "", ""), Arguments.of("Whitespace‑only pattern should be preserved", "   ", "   "), Arguments.of("Pattern with escape sequences and special characters must be preserved exactly", "%replace(%msg){'\\\\d','X'}", "%replace(%msg){'\\\\d','X'}"));
    }

    @Test
    @DisplayName("getPattern() returns null when no pattern has been set")
    void getPatternReturnsNullByDefault() {
        // Given: a newly constructed encoder (setup in @BeforeEach)
        // When
        String actual = encoder.getPattern();
        // Then
        assertNull(actual, "Pattern should be null before any call to setPattern()");
    }

    @Test
    @DisplayName("getPattern() returns the value previously set via setPattern(String)")
    void getPatternReturnsValueSetEarlier() {
        // Given
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        encoder.setPattern(expectedPattern);
        // When
        String actual = encoder.getPattern();
        // Then
        assertEquals(expectedPattern, actual, "getPattern() should return the exact string supplied to setPattern()");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("patternRetrievalProvider")
    @DisplayName("Pattern retrieval scenarios")
    void patternRetrievalTests(String description, String patternToSet, String expected) {
        // Given
        encoder.setPattern(patternToSet);
        // When
        String actual = encoder.getPattern();
        // Then
        assertEquals(expected, actual, () -> "Failed retrieval test: " + description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("patternOverwriteProvider")
    @DisplayName("Pattern overwrite scenarios")
    void patternOverwriteTests(String description, String firstPattern, String secondPattern, String expected) {
        // Given – first set
        encoder.setPattern(firstPattern);
        // When – second set overwrites the first
        encoder.setPattern(secondPattern);
        // Then
        assertEquals(expected, encoder.getPattern(), () -> "Failed overwrite test: " + description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("patternEdgeCasesProvider")
    @DisplayName("Pattern edge case scenarios")
    void patternEdgeCasesTests(String description, String patternToSet, String expected) {
        // Given
        encoder.setPattern(patternToSet);
        // When
        String actual = encoder.getPattern();
        // Then
        assertEquals(expected, actual, () -> "Failed edge‑case test: " + description);
    }
}
