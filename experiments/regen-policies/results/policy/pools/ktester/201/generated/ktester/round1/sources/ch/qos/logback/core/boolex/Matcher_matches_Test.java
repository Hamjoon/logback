package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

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
        // Explicitly release references – helps the GC in large test suites
        matcher = null;
        context = null;
    }

    private static Stream<Arguments> unicodeCaseProvider() {
        return Stream.of(// unicodeCase = true, caseSensitive = false → should match
        Arguments.of(true, false, true, "\\u00E9", "Éclair"), // unicodeCase = false, caseSensitive = false → should NOT match
        Arguments.of(false, false, false, "\\u00E9", "Éclair"));
    }

    @Test
    void testFullRegionMatch() throws Exception {
        matcher.setRegex(".*test.*");
        matcher.start();
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void testPartialRegionMatch() throws Exception {
        matcher.setRegex("test");
        matcher.start();
        assertTrue(matcher.matches("test"));
        assertTrue(matcher.matches("xxxxtest"));
        assertTrue(matcher.matches("testxxxx"));
        assertTrue(matcher.matches("xxxxtestxxxx"));
    }

    @Test
    void testCaseInsensitiveMatch() throws Exception {
        matcher.setRegex("test");
        // turn off case‑sensitivity
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("tEst"));
        assertTrue(matcher.matches("tESt"));
        assertTrue(matcher.matches("TesT"));
    }

    @Test
    void testCaseSensitiveMatch() throws Exception {
        matcher.setRegex("test");
        // enforce case‑sensitivity
        matcher.setCaseSensitive(true);
        matcher.start();
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertFalse(matcher.matches("tESt"));
        assertFalse(matcher.matches("TesT"));
    }

    @Test
    void testMatchesWhenNotStartedThrowsEvaluationException() {
        matcher.setRegex("test");
        // deliberately do NOT call matcher.start()
        EvaluationException thrown = assertThrows(EvaluationException.class, () -> matcher.matches("test"));
        assertTrue(thrown.getMessage().contains("Matcher [test] not started"));
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_inputMatchesRegex() throws Exception {
        // regex ^hello.*world$ should match the whole input string
        matcher.setRegex("^hello.*world$");
        matcher.start();
        assertTrue(matcher.matches("hello wonderful world"), "Expected true because the input satisfies the regex");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_inputDoesNotMatchRegex() throws Exception {
        matcher.setRegex("^hello.*world$");
        matcher.start();
        assertFalse(matcher.matches("goodbye cruel world"), "Expected false because the input does not satisfy the regex");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherNotStarted_throwsEvaluationException() {
        matcher.setRegex(".*");
        // deliberately do NOT call matcher.start()
        EvaluationException thrown = assertThrows(EvaluationException.class, () -> matcher.matches("any string"), "Calling matches() without start() must throw EvaluationException");
        assertTrue(thrown.getMessage().contains("Matcher [.*] not started"), "Exception message should contain the regex that was set");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_nullInput_throwsNullPointerException() {
        matcher.setRegex(".*");
        matcher.start();
        assertThrows(NullPointerException.class, () -> matcher.matches(null), "Pattern.matcher(null) should propagate NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_emptyInputMatchesEmptyRegex() throws Exception {
        // matches only the empty string
        matcher.setRegex("^$");
        matcher.start();
        assertTrue(matcher.matches(""), "Empty input should match regex '^$'");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_wildcardMatchesNonEmptyInput() throws Exception {
        matcher.setRegex(".*");
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(false);
        matcher.start();
        assertTrue(matcher.matches("any non‑empty string"), "Wildcard '.*' must find a match in any non‑empty input");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_emptyRegexMatchesAnyInput() throws Exception {
        // empty pattern matches at every position
        matcher.setRegex("");
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(false);
        matcher.start();
        assertTrue(matcher.matches("some text"), "An empty regex should match any input string");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_caseInsensitiveMatch() throws Exception {
        matcher.setRegex("HeLLo");
        // disable case sensitivity
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(false);
        matcher.start();
        assertTrue(matcher.matches("hello world"), "Case‑insensitive matcher should match regardless of case");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_caseSensitiveMismatch() throws Exception {
        matcher.setRegex("HeLLo");
        // enforce case sensitivity
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(false);
        matcher.start();
        assertFalse(matcher.matches("hello world"), "Case‑sensitive matcher should not match different case");
    }

    // -----------------------------------------------------------------
    @Test
    void matcherStarted_zeroLengthQuantifierMatchesEmptyInput() throws Exception {
        // can match zero occurrences
        matcher.setRegex("a*");
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(false);
        matcher.start();
        assertTrue(matcher.matches(""), "Pattern a* should match an empty string (zero‑length match)");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] unicodeCase={1}, caseSensitive={2} => expected={0}")
    @MethodSource("unicodeCaseProvider")
    void matcherStarted_unicodeCaseEffect(boolean expected, boolean caseSensitive, boolean unicodeCase, String regex, String input) throws Exception {
        matcher.setRegex(regex);
        matcher.setCaseSensitive(caseSensitive);
        matcher.setUnicodeCase(unicodeCase);
        matcher.start();
        assertEquals(expected, matcher.matches(input), () -> String.format("With caseSensitive=%s, unicodeCase=%s, regex='%s' and input='%s'", caseSensitive, unicodeCase, regex, input));
    }
}