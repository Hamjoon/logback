package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class PatternLayoutEncoderBase_getPattern_Test {

    /**
     * Concrete instance of the class under test.
     */
    private PatternLayoutEncoderBase<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous concrete subclass – PatternLayoutEncoderBase is
        // not abstract in the provided snippet, but in the real Logback code it
        // is abstract. Using an anonymous class works for both cases.
        encoder = new PatternLayoutEncoderBase<String>() {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the reference; not strictly necessary but keeps the pattern
        // consistent with the template.
        encoder = null;
    }

    /**
     * Provides a series of pattern strings (including {@code null}) that are
     * set via {@code setPattern()} and then read back with {@code getPattern()}.
     *
     * <p>Each argument corresponds to one test case from the supplied JSON:
     * <ul>
     *   <li>null – default state</li>
     *   <li>"Hello %msg%n" – simple literal</li>
     *   <li>"" – empty string</li>
     *   <li>"   " – whitespace only</li>
     *   <li>"!@#$%^&*()_+-=[]{}|;':\",.<>/?`~" – special characters</li>
     *   <li>"a" – single‑character pattern</li>
     *   <li>"x%date{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n" – realistic Logback pattern</li>
     *   <li>LONG_PATTERN – 10 000‑character string</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> providePatterns() {
        // 10k characters
        String longPattern = "L".repeat(10_000);
        return Stream.of(Arguments.of(null, "When no pattern has been set, getPattern() should return null (default field value)."), Arguments.of("Hello %msg%n", "After calling setPattern(\"Hello %msg%n\"), getPattern() must return the exact string that was set."), Arguments.of("", "Setting an empty string as the pattern should be reflected by getPattern() returning an empty string."), Arguments.of("   ", "When the pattern consists only of whitespace characters, getPattern() should return that whitespace unchanged."), Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "Special characters in the pattern must be returned verbatim by getPattern()."), Arguments.of("a", "A single‑character pattern should be returned correctly."), Arguments.of("x%date{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n", "A realistic Logback pattern containing conversion words should be returned unchanged."), Arguments.of(longPattern, "After setting a very long pattern (e.g., 10,000 characters), getPattern() should return the full string without truncation."));
    }

    @Test
    @DisplayName("getPattern() returns null when no pattern has been set")
    void getPatternReturnsNullByDefault() {
        // When the encoder is freshly created the internal `pattern` field
        // has never been assigned – it should therefore be {@code null}.
        String result = encoder.getPattern();
        assertNull(result, "Pattern should be null before it is set");
    }

    @Test
    @DisplayName("getPattern() returns the value previously set via setPattern()")
    void getPatternReturnsValueSetBySetter() {
        // Verify the basic contract: after calling the setter, the getter
        // must return exactly the same string instance.
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        encoder.setPattern(expectedPattern);
        String actualPattern = encoder.getPattern();
        assertEquals(expectedPattern, actualPattern, "Pattern returned by getPattern() should match the value set by setPattern()");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("providePatterns")
    @DisplayName("getPattern() returns exactly what was set via setPattern()")
    void getPatternReturnsExactlyWhatWasSet(String pattern, String description) {
        // Arrange – set the pattern (null is also a valid input)
        encoder.setPattern(pattern);
        // Act – read it back
        String actual = encoder.getPattern();
        // Assert – the getter must return the same reference/value that was set
        assertEquals(pattern, actual, () -> "Failed case: " + description);
    }

    @Test
    @DisplayName("Second call to setPattern() overwrites the previous value")
    void setPatternOverwritesPreviousValue() {
        // First pattern
        encoder.setPattern("firstPattern");
        // Overwrite with a second pattern
        encoder.setPattern("secondPattern");
        assertEquals("secondPattern", encoder.getPattern(), "The latest call to setPattern() must replace any previous value.");
    }

    @Test
    @DisplayName("Calling setPattern(null) explicitly resets the stored pattern to null")
    void setPatternExplicitNullResetsToNull() {
        // Initialise with a non‑null value to ensure we really reset.
        encoder.setPattern("notNull");
        // Reset to null
        encoder.setPattern(null);
        assertNull(encoder.getPattern(), "After setPattern(null) the getter should return null.");
    }

    @Test
    @DisplayName("Changing unrelated property does not affect stored pattern")
    void unrelatedPropertyDoesNotAffectPattern() {
        // Set a known pattern
        encoder.setPattern("headerTest");
        // Change a different property
        encoder.setOutputPatternAsHeader(true);
        // Verify the pattern is untouched
        assertEquals("headerTest", encoder.getPattern(), "Changing outputPatternAsHeader must not modify the stored pattern.");
    }
}
