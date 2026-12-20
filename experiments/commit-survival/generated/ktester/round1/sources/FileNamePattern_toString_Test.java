package ch.qos.logback.core.rolling.helper;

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

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toString_Test {

    /**
     * Shared {@link Context} used for all test instances.
     */
    private static Context sharedContext;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a ContextBase once for the whole test suite.
        sharedContext = new ContextBase();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No explicit cleanup required for ContextBase, but we null the reference
        // to help the GC in long‑running test suites.
        sharedContext = null;
    }

    /**
     * Provides the data for {@link #toStringReturnsPatternAfterSetPattern(String, String)}.
     */
    static Stream<Arguments> patternProvider() {
        return Stream.of(// default value – pattern not set (null)
        Arguments.of(null, null), // empty string
        Arguments.of("", ""), // typical rolling file name pattern
        Arguments.of("log-%d{yyyy-MM-dd}.%i.txt", "log-%d{yyyy-MM-dd}.%i.txt"), // special characters
        Arguments.of("special_!@#$%^&*()_pattern", "special_!@#$%^&*()_pattern"), // literal string "null"
        Arguments.of("null", "null"), // leading & trailing whitespace
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   "), // escape characters (tab, newline, carriage return)
        Arguments.of("\tTabbed\nNewLine\rCarriageReturn", "\tTabbed\nNewLine\rCarriageReturn"), // Unicode emoji characters
        Arguments.of("😀🚀🌟", "😀🚀🌟"), // very long string (1000 'a' characters)
        Arguments.of(generateLongString(1000), generateLongString(1000)));
    }

    /**
     * Helper that creates a string consisting of {@code length} repetitions of the
     * character {@code 'a'}.
     */
    private static String generateLongString(int length) {
        return "a".repeat(length);
    }

    /**
     * Verify that {@code toString()} returns the exact pattern that was supplied
     * when the pattern does not contain any back‑slashes.
     */
    @Test
    void toStringReturnsExactPatternWhenNoSlashifyNeeded() {
        // given
        String pattern = "myLog-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, sharedContext);
        // when
        String result = fnp.toString();
        // then
        assertEquals(pattern, result, "toString() should return the original pattern when no slashification is required");
    }

    /**
     * Verify that back‑slashes in the supplied pattern are converted to forward
     * slashes (the behaviour of {@code FileFilterUtil.slashify}) and that the
     * converted pattern is what {@code toString()} returns.
     */
    @Test
    void toStringReturnsSlashifiedPattern() {
        // given
        // The pattern contains Windows‑style back‑slashes.
        String rawPattern = "some\\path\\to\\file-%d{yyyy}.log";
        // Expected result after slashification.
        String expectedPattern = "some/path/to/file-%d{yyyy}.log";
        FileNamePattern fnp = new FileNamePattern(rawPattern, sharedContext);
        // when
        String result = fnp.toString();
        // then
        assertEquals(expectedPattern, result, "toString() should return the slashified version of the supplied pattern");
    }

    /**
     * Ensure that {@code toString()} never returns {@code null} for a valid
     * pattern, even when the pattern is an empty string.
     */
    @Test
    void toStringNeverReturnsNullForEmptyPattern() {
        // given
        String emptyPattern = "";
        FileNamePattern fnp = new FileNamePattern(emptyPattern, sharedContext);
        // when
        String result = fnp.toString();
        // then
        assertNotNull(result, "toString() must not return null");
        assertEquals(emptyPattern, result, "toString() should return the empty pattern unchanged");
    }

    /**
     * Covers a broad set of inputs (null, empty, special characters, whitespace,
     * Unicode, very long strings) and asserts that {@code toString()} returns
     * exactly the value stored via {@link FileNamePattern#setPattern(String)}.
     */
    @ParameterizedTest(name = "{index}: setPattern({0}) => {1}")
    @MethodSource("patternProvider")
    void toStringReturnsPatternAfterSetPattern(String input, String expected) {
        // The constructor requires a non‑null pattern; we pass an empty string
        // and then set the real value via setPattern().
        FileNamePattern fnp = new FileNamePattern("", sharedContext);
        fnp.setPattern(input);
        assertEquals(expected, fnp.toString(), () -> "toString() should return the value set by setPattern()");
    }

    /**
     * When the instance is created with a {@code null} pattern (via constructor)
     * the internal field stays {@code null} and {@code toString()} returns {@code null}.
     */
    @Test
    void toStringReturnsNullWhenPatternIsNeverSet() {
        // given – constructor argument is null
        FileNamePattern fnp = new FileNamePattern(null, sharedContext);
        // when
        String result = fnp.toString();
        // then
        assertNull(result, "toString() should return null when the pattern field is null");
    }

    /**
     * After invoking {@link FileNamePattern#parse()}, the stored pattern must
     * remain unchanged and {@code toString()} should still return the original
     * pattern string.
     */
    @Test
    void toStringRemainsUnchangedAfterParse() {
        // given
        String pattern = "log-%d{yyyy-MM-dd}.%i.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, sharedContext);
        // when
        // internal parsing may create converters
        fnp.parse();
        String result = fnp.toString();
        // then
        assertEquals(pattern, result, "toString() must return the original pattern even after parse() is called");
    }
}
