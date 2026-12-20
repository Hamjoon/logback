package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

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
        // Clean up references – helps GC and avoids accidental reuse
        matcher = null;
        context = null;
    }

    private static Stream<Arguments> standardPatternProvider() {
        return Stream.of(Arguments.of("Typical pattern", "INFO.*", "INFO.*"), Arguments.of("Empty string", "", ""), Arguments.of("Null value", null, null), Arguments.of("Escaped date pattern", "^\\d{4}-\\d{2}-\\d{2}$", "^\\d{4}-\\d{2}-\\d{2}$"), Arguments.of("Character class with quantifier", ".*[a-zA-Z]+.*", ".*[a-zA-Z]+.*"));
    }

    private static Stream<Arguments> lifecyclePatternProvider() {
        return Stream.of(// set before start, then start, then stop – value must stay unchanged
        Arguments.of("Set before start, then start/stop", "STARTED", false, false), // set after stop – should be allowed
        Arguments.of("Set after stop", "AFTER_STOP", true, true));
    }

    private static Stream<Arguments> largeInputProvider() {
        String longRepetition = "a{0,1000}";
        String veryLongString = "x".repeat(10_000);
        return Stream.of(Arguments.of("Relatively long quantifier", longRepetition), Arguments.of("Very large plain string (10,000 chars)", veryLongString));
    }

    private static Stream<Arguments> specialConstructProvider() {
        return Stream.of(Arguments.of("Backreference", "(a)\\1"), Arguments.of("Alternation", "foo|bar"), Arguments.of("Non‑capturing group", "(?:abc)"), Arguments.of("Positive look‑ahead", "(?=abc)"), Arguments.of("Char class with escaped digit", "[a-z]{2,5}\\d+"));
    }

    @Test
    void testSetRegexStoresValue() {
        String regex = "abc.*def";
        matcher.setRegex(regex);
        assertEquals(regex, matcher.getRegex(), "Matcher#getRegex() should return the value supplied to setRegex()");
    }

    @Test
    void testFullRegionMatching() throws EvaluationException {
        matcher.setRegex(".*test.*");
        matcher.start();
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void testPartialRegionMatching() throws EvaluationException {
        matcher.setRegex("test");
        matcher.start();
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void testCaseInsensitiveMatching() throws EvaluationException {
        matcher.setRegex("test");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("tEst"));
        assertTrue(matcher.matches("tESt"));
        assertTrue(matcher.matches("TesT"));
    }

    @Test
    void testCaseSensitiveMatching() throws EvaluationException {
        matcher.setRegex("test");
        matcher.setCaseSensitive(true);
        matcher.start();
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertFalse(matcher.matches("tESt"));
        assertFalse(matcher.matches("TesT"));
        // Positive control – the exact case should match
        assertTrue(matcher.matches("test"));
    }

    /**
     * Test a variety of standard regex strings, including empty and {@code null}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardPatternProvider")
    void testSetRegexStandardPatterns(String description, String regex, String expected) {
        // Act
        matcher.setRegex(regex);
        // Assert
        assertEquals(expected, matcher.getRegex(), "Unexpected stored regex for case: " + description);
    }

    /**
     * Verify that {@code setRegex} works correctly before and after lifecycle
     * transitions (start/stop).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("lifecyclePatternProvider")
    void testSetRegexAfterLifecycleChanges(String description, String regex, boolean startFirst, boolean stopFirst) {
        // Optional start before setting the regex
        if (startFirst) {
            matcher.start();
        }
        // Set the regex
        matcher.setRegex(regex);
        assertEquals(regex, matcher.getRegex(), "Regex should be stored correctly before any further lifecycle changes.");
        // Optional stop after setting the regex
        if (stopFirst) {
            matcher.stop();
        }
        // Change the regex again after stop (if we stopped)
        String newRegex = regex + "_CHANGED";
        matcher.setRegex(newRegex);
        assertEquals(newRegex, matcher.getRegex(), "Regex should be updatable after stop().");
    }

    /**
     * Stress tests with very large regex strings.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largeInputProvider")
    void testSetRegexLargeInput(String description, String regex) {
        matcher.setRegex(regex);
        assertEquals(regex, matcher.getRegex(), "Large regex should be stored without truncation for case: " + description);
        // Additional sanity check: length matches expectation
        assertEquals(regex.length(), matcher.getRegex().length(), "Stored regex length mismatch for case: " + description);
    }

    /**
     * Ensure that special regex constructs containing back‑slashes,
     * alternation, non‑capturing groups, look‑aheads, etc. are stored verbatim.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialConstructProvider")
    void testSetRegexSpecialConstructs(String description, String regex) {
        matcher.setRegex(regex);
        assertEquals(regex, matcher.getRegex(), "Special construct should be preserved exactly for case: " + description);
    }
}
