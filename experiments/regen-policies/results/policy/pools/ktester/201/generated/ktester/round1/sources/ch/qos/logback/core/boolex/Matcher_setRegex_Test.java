package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Matcher_setRegex_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps the garbage collector and isolates tests
        matcher = null;
        context = null;
    }

    /**
     * Provides a stream of arguments for the {@code setRegex_basicCases} test.
     * Each argument consists of:
     * <ul>
     *   <li>the regex value to set (may be {@code null})</li>
     *   <li>a description used only for readability in the test name</li>
     * </ul>
     */
    private static Stream<Arguments> basicRegexProvider() {
        return Stream.of(Arguments.of(".*", "standard simple pattern"), Arguments.of("", "empty string"), Arguments.of(null, "null value"), Arguments.of("[A-Z]+\\d{3}", "complex pattern with character class and quantifier"), Arguments.of("(?i)test", "inline flag pattern"));
    }

    /**
     * Provides a stream of arguments for the {@code setRegex_additionalCases} test.
     */
    private static Stream<Arguments> additionalRegexProvider() {
        // 1 KiB of 'a' characters – sufficiently long for the test
        String longAString = "a".repeat(1024);
        return Stream.of(Arguments.of(longAString, "very long string of 'a's"), Arguments.of("C:\\\\Program Files\\\\.*", "escaped backslashes"), Arguments.of("π+δ*", "unicode characters"), Arguments.of("   ", "whitespace‑only string (three spaces)"), Arguments.of("line1\\nline2", "embedded newline escape sequence"), Arguments.of("(?x) a # comment", "inline comment with whitespace‑mode flag"));
    }

    @Test
    void setRegexStoresValue() {
        // GIVEN
        String regex = ".*hello.*";
        // WHEN
        matcher.setRegex(regex);
        // start to initialise internal Pattern
        matcher.start();
        // THEN
        assertEquals(regex, matcher.getRegex(), "Matcher#getRegex() should return the regex that was set via setRegex()");
    }

    @Test
    void setRegexWithSimplePatternMatchesCorrectly() throws EvaluationException {
        // GIVEN
        matcher.setRegex("test");
        matcher.start();
        // WHEN / THEN
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void setRegexWithWildcardPatternMatchesWholeString() throws EvaluationException {
        // GIVEN
        matcher.setRegex(".*test.*");
        matcher.start();
        // WHEN / THEN
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void setRegexWhenNullResultsInNoMatch() throws EvaluationException {
        // GIVEN
        matcher.setRegex(null);
        matcher.start();
        // WHEN / THEN
        // According to Matcher contract, a null regex should never match any input.
        // If the implementation treats null as "match nothing", the result is false.
        assertFalse(matcher.matches("anything"));
    }

    @Test
    void setRegexAfterStartUpdatesBehaviour() throws EvaluationException {
        // GIVEN
        matcher.setRegex("first");
        matcher.start();
        assertTrue(matcher.matches("first"));
        // WHEN
        matcher.setRegex("second");
        // Need to restart to re‑compile the new pattern
        matcher.stop();
        matcher.start();
        // THEN
        assertFalse(matcher.matches("first"));
        assertTrue(matcher.matches("second"));
    }

    @ParameterizedTest(name = "[{index}] setRegex with {1}")
    @MethodSource("basicRegexProvider")
    void setRegex_basicCases(String regex, String _description) {
        // GIVEN – the regex value is supplied via the test parameters
        // WHEN
        matcher.setRegex(regex);
        // No need to start the matcher for this verification; we only care about storage.
        // THEN
        if (regex == null) {
            assertNull(matcher.getRegex(), "Matcher#getRegex() should return null when setRegex(null) is called");
        } else {
            assertEquals(regex, matcher.getRegex(), "Matcher#getRegex() should return the exact string that was set");
        }
    }

    @ParameterizedTest(name = "[{index}] setRegex with {1}")
    @MethodSource("additionalRegexProvider")
    void setRegex_additionalCases(String regex, String _description) {
        // GIVEN – regex supplied via arguments
        // WHEN
        matcher.setRegex(regex);
        // THEN
        assertEquals(regex, matcher.getRegex(), "Matcher#getRegex() must preserve the exact input string, including escapes and Unicode");
    }

    /**
     * Verifies that multiple successive calls to {@code setRegex} overwrite the previous value.
     */
    @Test
    void setRegex_multipleAssignmentsOverwritePreviousValue() {
        // GIVEN
        matcher.setRegex("firstPattern");
        assertEquals("firstPattern", matcher.getRegex(), "Initial assignment should be stored correctly");
        // WHEN – second assignment
        matcher.setRegex("secondPattern");
        // THEN
        assertEquals("secondPattern", matcher.getRegex(), "The second call to setRegex should replace the earlier value");
    }
}