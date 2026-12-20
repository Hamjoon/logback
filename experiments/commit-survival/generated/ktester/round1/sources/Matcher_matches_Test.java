package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Matcher_matches_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and Matcher before each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps the GC and makes sure a failing test does
        // not affect the next one.
        matcher = null;
        context = null;
    }

    private static Stream<Arguments> provideSuccessfulMatches() {
        return Stream.of(// substring match
        Arguments.of("foo", "foobar"), // anchored exact match
        Arguments.of("^abc$", "abc"));
    }

    private static Stream<Arguments> provideUnsuccessfulMatches() {
        return Stream.of(Arguments.of("foo", "barbaz"), Arguments.of("xyz", ""));
    }

    private static Stream<Arguments> provideEmptyRegexInputs() {
        return Stream.of(Arguments.of("anyString"), Arguments.of(""));
    }

    private static Stream<Arguments> provideCaseInsensitiveInputs() {
        return Stream.of(Arguments.of("abcDEF"), Arguments.of("ABCdef"));
    }

    private static Stream<Arguments> provideUnicodeCaseInputs() {
        return Stream.of(// German sharp‑s
        Arguments.of("SS", "ß"), // Turkish dotted capital I
        Arguments.of("i", "İ"));
    }

    @Test
    void testFullRegion() throws Exception {
        matcher.setRegex(".*test.*");
        matcher.start();
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void testPartRegion() throws Exception {
        matcher.setRegex("test");
        matcher.start();
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void testCaseInsensitive() throws Exception {
        matcher.setRegex("test");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("tEst"));
        assertTrue(matcher.matches("tESt"));
        assertTrue(matcher.matches("TesT"));
    }

    @Test
    void testCaseSensitive() throws Exception {
        matcher.setRegex("test");
        matcher.setCaseSensitive(true);
        matcher.start();
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertFalse(matcher.matches("tESt"));
        assertFalse(matcher.matches("TesT"));
    }

    @Test
    void testNotStartedThrowsException() {
        matcher.setRegex("test");
        // deliberately NOT calling matcher.start()
        EvaluationException thrown = assertThrows(EvaluationException.class, () -> matcher.matches("anything"), "Expected matches() to throw EvaluationException when matcher is not started");
        assertTrue(thrown.getMessage().contains("Matcher [test] not started"));
    }

    /**
     * Branch: start flag is false (should throw EvaluationException).
     * The regex is left {@code null} to match the expected message.
     */
    @Test
    void startFlagFalseWithNullRegexThrowsException() {
        // No regex is set -> matcher.getRegex() returns null
        // Do NOT call matcher.start()
        EvaluationException ex = assertThrows(EvaluationException.class, () -> matcher.matches("anyString"), "matches() must throw when the matcher has not been started");
        assertTrue(ex.getMessage().contains("Matcher [null] not started"));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] regex=\"{0}\" input=\"{1}\"")
    @MethodSource("provideSuccessfulMatches")
    void successfulMatchWhenStarted(String regex, String input) throws Exception {
        matcher.setRegex(regex);
        matcher.start();
        assertTrue(matcher.matches(input), () -> "Expected true for regex=\"" + regex + "\" and input=\"" + input + "\"");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] regex=\"{0}\" input=\"{1}\"")
    @MethodSource("provideUnsuccessfulMatches")
    void noMatchWhenPatternNotFound(String regex, String input) throws Exception {
        matcher.setRegex(regex);
        matcher.start();
        assertFalse(matcher.matches(input), () -> "Expected false for regex=\"" + regex + "\" and input=\"" + input + "\"");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input=\"{0}\"")
    @MethodSource("provideEmptyRegexInputs")
    void emptyRegexMatchesAnyInput(String input) throws Exception {
        // empty pattern
        matcher.setRegex("");
        matcher.start();
        assertTrue(matcher.matches(input), () -> "Empty regex should match input=\"" + input + "\"");
    }

    // -----------------------------------------------------------------
    @Test
    void nullInputPropagatesNullPointerException() {
        matcher.setRegex("something");
        matcher.start();
        assertThrows(NullPointerException.class, () -> matcher.matches(null), "Passing null to matches() should propagate NullPointerException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input=\"{0}\"")
    @MethodSource("provideCaseInsensitiveInputs")
    void caseInsensitiveMatching(String input) throws Exception {
        matcher.setRegex("abcdef");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.matches(input), () -> "Case‑insensitive regex should match input=\"" + input + "\"");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] regex=\"{0}\" input=\"{1}\"")
    @MethodSource("provideUnicodeCaseInputs")
    void unicodeCaseMatching(String regex, String input) throws Exception {
        matcher.setRegex(regex);
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.matches(input), () -> "Unicode case regex \"" + regex + "\" should match input \"" + input + "\"");
    }

    // -----------------------------------------------------------------
    @Test
    void startedButPatternIsNullThrowsException() {
        // Do NOT set a regex – it stays null.
        // Calling start() should set the start flag to true but leave pattern null.
        matcher.start();
        // The exact exception type depends on Matcher.start() implementation.
        // We accept IllegalStateException or NullPointerException.
        Exception ex = assertThrows(Exception.class, () -> matcher.matches("anything"), "Calling matches() when start flag is true but pattern is null should fail");
        assertTrue(ex instanceof IllegalStateException || ex instanceof NullPointerException, "Expected IllegalStateException or NullPointerException, got " + ex);
    }
}
