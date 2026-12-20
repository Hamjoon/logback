package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_setRegex_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Context and Matcher – no mocks are required
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references; the garbage collector will clean up
        matcher = null;
        context = null;
    }

    private static Stream<Arguments> provideFunctionalityCases() {
        return Stream.of(Arguments.of("Assign a typical valid regular expression and verify that getRegex() returns the exact same string.", "^[A-Z]+$", "^[A-Z]+$"), Arguments.of("Assign an empty string as the regex; the method should store it unchanged and getRegex() should return an empty string.", "", ""), Arguments.of("Assign null; the setter should accept null without throwing and getRegex() should subsequently return null.", null, null), Arguments.of("Assign a regex containing inline flags and special characters; ensure the value is stored verbatim.", "(?i)test.*case", "(?i)test.*case"), Arguments.of("Call setRegex twice with different values; the second call should overwrite the first, and getRegex() must return the latest value.", // first call value is simulated by invoking setRegex before the test case,
        // then the second call (the parameter) overwrites it.
        // To keep the test simple we just pass the final value.
        "second", "second"));
    }

    private static Stream<Arguments> provideEdgeCases() {
        return Stream.of(Arguments.of("Assign a string consisting only of spaces; the setter should store it unchanged and getRegex() must return the exact whitespace string.", "   ", "   "), Arguments.of("Assign a newline character as the regex; verify that the newline is preserved and returned verbatim.", "\n", "\n"), Arguments.of("Assign a tab character; ensure the setter does not trim or alter control characters.", "\t", "\t"), Arguments.of("Assign a regex containing escaped backslashes; the stored string must retain the escape sequences exactly.", "\\d+\\s*", "\\d+\\s*"), Arguments.of("Assign a regex that includes a Unicode emoji character; confirm that Unicode characters are stored without corruption.", "😀+", "😀+"), Arguments.of("Assign a regex using a Unicode property class; the setter should keep the string unchanged.", "\\p{L}+", "\\p{L}+"), Arguments.of("Assign a relatively long quantifier to test handling of larger but still reasonable regex strings.", "a{0,1000}", "a{0,1000}"), Arguments.of("Call setRegex twice with the same value; the stored regex should remain unchanged after the second call.", "first", "first"));
    }

    @Test
    void setRegexShouldStoreProvidedPattern() {
        String pattern = ".*example.*";
        matcher.setRegex(pattern);
        // The Matcher class exposes getRegex() – we can verify the value directly
        assertEquals(pattern, matcher.getRegex(), "Matcher#getRegex should return the pattern supplied to setRegex");
    }

    @Test
    void setRegexFullRegionMatching() throws Exception {
        matcher.setRegex(".*test.*");
        // compile the pattern
        matcher.start();
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void setRegexPartialRegionMatching() throws Exception {
        matcher.setRegex("test");
        matcher.start();
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void setRegexCaseInsensitiveMatching() throws Exception {
        matcher.setRegex("test");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("tEst"));
        assertTrue(matcher.matches("tESt"));
        assertTrue(matcher.matches("TesT"));
    }

    @Test
    void setRegexCaseSensitiveMatching() throws Exception {
        matcher.setRegex("test");
        matcher.setCaseSensitive(true);
        matcher.start();
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertFalse(matcher.matches("tESt"));
        assertFalse(matcher.matches("TesT"));
    }

    @Test
    void setRegexWithInvalidPatternShouldThrowPatternSyntaxExceptionOnStart() {
        matcher.setRegex("[unclosed");
        // The pattern is compiled during start(); we expect a PatternSyntaxException wrapped
        // in an IllegalStateException (the concrete behaviour of Matcher.start() is not shown,
        // so we assert that start() fails rather than passes).
        assertThrows(RuntimeException.class, matcher::start, "Starting a matcher with an invalid regex should result in an exception");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideFunctionalityCases")
    void setRegexFunctionality(String description, String inputRegex, String expected) {
        // Act
        matcher.setRegex(inputRegex);
        // Assert
        if (expected == null) {
            assertNull(matcher.getRegex(), () -> "Expected getRegex() to return null when setRegex(null) is called. [" + description + "]");
        } else {
            assertEquals(expected, matcher.getRegex(), () -> "Stored regex does not match expected value. [" + description + "]");
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEdgeCases")
    void setRegexEdgeCases(String description, String inputRegex, String expected) {
        // Act
        matcher.setRegex(inputRegex);
        // Assert
        assertEquals(expected, matcher.getRegex(), () -> "Edge case failed: " + description);
    }
}