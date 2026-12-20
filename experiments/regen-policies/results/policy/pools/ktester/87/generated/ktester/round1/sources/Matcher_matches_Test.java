package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

// Mockito not strictly needed but kept per template
@ExtendWith(MockitoExtension.class)
class Matcher_matches_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

    private static Stream<Arguments> provideMatchingCases() {
        return Stream.of(// simple literal match
        Arguments.of("Input contains the word 'error' (regex \"error\")", "error", "error: something went wrong"), // case‑insensitive via inline flag
        Arguments.of("Input contains 'ERROR' with case‑insensitive regex \"(?i)error\"", "(?i)error", "ERROR: case insensitive test"));
    }

    private static Stream<Arguments> provideNonMatchingCases() {
        return Stream.of(Arguments.of("Input without the word 'error' (regex \"error\")", "error", "warning: all good"), Arguments.of("Empty input with non‑empty regex", "error", ""));
    }

    private static Stream<Arguments> provideNotStartedInputs() {
        return Stream.of(Arguments.of("Any string while matcher not started", "any string"), Arguments.of("Null input while matcher not started", null));
    }

    /**
     * Sets a private field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the value to set
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to set private field '" + fieldName + "'", e);
        }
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
        EvaluationException thrown = assertThrows(EvaluationException.class, () -> matcher.matches("test"), "Expected matches() to throw, but it didn't");
        assertTrue(thrown.getMessage().contains("Matcher [test] not started"));
    }

    /**
     * Parameterised test for inputs that SHOULD match the configured regex.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideMatchingCases")
    void matcherStarted_InputMatchesRegex(String description, String regex, String input) throws Exception {
        matcher.setRegex(regex);
        matcher.start();
        assertTrue(matcher.matches(input), description);
    }

    /**
     * Parameterised test for inputs that SHOULD NOT match the configured regex.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNonMatchingCases")
    void matcherStarted_InputDoesNotMatchRegex(String description, String regex, String input) throws Exception {
        matcher.setRegex(regex);
        matcher.start();
        assertFalse(matcher.matches(input), description);
    }

    /**
     * Verifies that calling {@code matches()} before {@code start()} always throws
     * {@link EvaluationException}, regardless of the supplied argument (including {@code null}).
     */
    @ParameterizedTest(name = "[{index}] Not started – input: {1}")
    @MethodSource("provideNotStartedInputs")
    void matcherNotStarted_ThrowsEvaluationException(String description, String input) {
        matcher.setRegex("error");
        // do NOT call matcher.start()
        EvaluationException ex = assertThrows(EvaluationException.class, () -> matcher.matches(input), description);
        assertTrue(ex.getMessage().contains("Matcher [error] not started"));
    }

    /**
     * When the matcher is started but the supplied input is {@code null},
     * {@link java.util.regex.Pattern#matcher(CharSequence)} throws a
     * {@link NullPointerException}.  The test confirms this behaviour.
     */
    @Test
    void matcherStarted_NullInput_ThrowsNullPointerException() throws Exception {
        matcher.setRegex("error");
        matcher.start();
        assertThrows(NullPointerException.class, () -> matcher.matches(null));
    }

    /**
     * Simulates a situation where the internal {@code start} flag is {@code true}
     * but the {@code pattern} field is still {@code null} (e.g., the object was
     * manually tampered with).  The expectation is a {@link NullPointerException}
     * when {@code matches()} tries to call {@code pattern.matcher(...)}.
     */
    @Test
    void matcherStartFlagTrueButPatternNull_ThrowsNullPointerException() throws Exception {
        // set regex so that start() would normally compile a pattern
        matcher.setRegex("error");
        // Use reflection to flip the private 'start' flag without invoking start()
        setPrivateField(matcher, "start", true);
        // Ensure 'pattern' stays null (it is by default)
        // Now calling matches() should hit a NPE because pattern is null
        assertThrows(NullPointerException.class, () -> matcher.matches("any string"));
    }
}
