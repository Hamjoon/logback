package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class Matcher_start_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation – it does not interfere with the
        // behaviour we want to test (i.e. start() logic).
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

    private static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(Arguments.of(true, false, "test", "test", true, false), Arguments.of(false, false, "test", "TEST", true, true), Arguments.of(false, true, "test", "TeSt", true, true));
    }

    /**
     * When the matcher has no name, start() must log an error and leave the
     * matcher in a non‑started state.
     */
    @Test
    void startFailsWhenNameIsNull() {
        // spy to verify the protected addError call
        Matcher spy = Mockito.spy(matcher);
        // remove the name
        spy.setName(null);
        // any regex is fine
        spy.setRegex(".*");
        spy.start();
        assertFalse(spy.isStarted(), "Matcher should not be started when name is missing");
        verify(spy).addError("All Matcher objects must be named");
    }

    /**
     * A valid regular expression should compile successfully and the matcher
     * should report as started.
     */
    @Test
    void startSucceedsWithValidRegex() throws Exception {
        matcher.setRegex("test");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started after a valid regex");
        assertTrue(matcher.matches("test"));
    }

    /**
     * An invalid regular expression must cause start() to log an error and
     * keep the matcher non‑started.
     */
    @Test
    void startFailsWithInvalidRegex() {
        Matcher spy = Mockito.spy(matcher);
        // malformed regex
        spy.setRegex("[");
        spy.start();
        assertFalse(spy.isStarted(), "Matcher should not be started when regex is invalid");
        verify(spy).addError(startsWith("Failed to compile regex ["), any(PatternSyntaxException.class));
    }

    /**
     * When case sensitivity is disabled, the compiled pattern must be
     * CASE_INSENSITIVE and therefore match upper‑case input.
     */
    @Test
    void startCaseInsensitiveMatchesUpperCase() throws Exception {
        matcher.setRegex("test");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("TeSt"));
    }

    /**
     * When case sensitivity is enabled (default), upper‑case input must not
     * match the lower‑case pattern.
     */
    @Test
    void startCaseSensitiveDoesNotMatchUpperCase() throws Exception {
        matcher.setRegex("test");
        // explicit, though true by default
        matcher.setCaseSensitive(true);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("TeSt"));
    }

    /**
     * Verify that a newly created matcher reports not started before start()
     * and becomes started afterwards.
     */
    @Test
    void startFlagStateVerification() {
        Matcher fresh = new Matcher();
        fresh.setContext(new ContextBase());
        fresh.setName("stateMatcher");
        fresh.setRegex(".*");
        assertFalse(fresh.isStarted(), "Matcher should be not started before start()");
        fresh.start();
        assertTrue(fresh.isStarted(), "Matcher should be started after successful start()");
    }

    /**
     * Canonical equivalence flag (CANON_EQ) – the pattern should treat
     * canonically equivalent Unicode sequences as equal.
     */
    @Test
    void patternCompilationCanonicalEquivalence() throws Exception {
        matcher.setName("canonMatcher");
        // a + combining acute accent
        matcher.setRegex("^a\\u0301$");
        matcher.setCanonEq(true);
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(false);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started with canonEq");
        // 'á' (U+00E1) is canonically equivalent to 'a' + combining acute
        assertTrue(matcher.matches("\u00E1"), "Canonical equivalent character should match");
    }

    /**
     * Unicode case folding – with UNICODE_CASE and CASE_INSENSITIVE the pattern
     * should match the German sharp‑s (ß) against "SS".
     */
    @Test
    void patternCompilationUnicodeCaseFolding() throws Exception {
        matcher.setName("unicodeMatcher");
        matcher.setRegex("^ß$");
        // enables CASE_INSENSITIVE
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started with unicodeCase");
        assertTrue(matcher.matches("SS"), "Unicode case folding should allow \"ß\" to match \"SS\"");
        assertTrue(matcher.matches("ß"), "Original character should still match");
    }

    /**
     * All three flags combined (CASE_INSENSITIVE, CANON_EQ, UNICODE_CASE).
     */
    @Test
    void patternCompilationMultipleFlagsCombined() throws Exception {
        matcher.setName("multiFlagMatcher");
        // pre‑composed é
        matcher.setRegex("^\\u00E9$");
        matcher.setCaseSensitive(false);
        matcher.setCanonEq(true);
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started with multiple flags");
        // canonical equivalent: 'e' + combining acute
        assertTrue(matcher.matches("e\u0301"), "Canonical equivalent should match");
        // case‑insensitive Unicode: 'E' + combining acute
        assertTrue(matcher.matches("E\u0301"), "Case‑insensitive Unicode match should succeed");
    }

    /**
     * Null regex handling – Pattern.compile(null) throws NPE which is not
     * caught by start(). The matcher must stay non‑started.
     */
    @Test
    void nullRegexThrowsNullPointerException() {
        matcher.setName("nullRegexMatcher");
        matcher.setRegex(null);
        assertThrows(NullPointerException.class, matcher::start, "Calling start() with null regex should throw NPE");
        assertFalse(matcher.isStarted(), "Matcher must remain not started after NPE");
    }

    /**
     * Empty regex should compile and match only the empty input string.
     */
    @Test
    void emptyRegexMatchesOnlyEmptyInput() throws Exception {
        matcher.setName("emptyRegexMatcher");
        matcher.setRegex("");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started with empty regex");
        assertTrue(matcher.matches(""), "Empty input should match empty regex");
        assertFalse(matcher.matches("a"), "Non‑empty input must not match empty regex");
    }

    /**
     * Unicode case flag without CASE_INSENSITIVE – the matcher stays case‑sensitive.
     */
    @Test
    void unicodeCaseFlagWithoutCaseInsensitive() throws Exception {
        matcher.setName("unicodeOnlyMatcher");
        matcher.setRegex("^ß$");
        // keep case‑sensitive
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertTrue(matcher.matches("ß"), "\"ß\" should match itself");
        assertFalse(matcher.matches("SS"), "\"SS\" must not match when caseSensitive is true");
    }

    /**
     * Verify that DOTALL is **not** enabled – '.' must not match a newline.
     */
    @Test
    void dotDoesNotMatchNewlineWhenDotAllNotEnabled() throws Exception {
        matcher.setName("dotNoDotAllMatcher");
        matcher.setRegex("^.*$");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertFalse(matcher.matches("line1\nline2"), "Pattern without DOTALL must not match a string containing a newline");
    }

    /**
     * Idempotent start() – calling start() multiple times should not change the
     * started flag nor break matching.
     */
    @Test
    void idempotentStartInvocation() throws Exception {
        matcher.setName("repeatStartMatcher");
        matcher.setRegex("^repeat$");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.isStarted(), "First start() should set started flag");
        // second invocation – should simply re‑compile
        matcher.start();
        assertTrue(matcher.isStarted(), "Second start() must keep started flag true");
        assertTrue(matcher.matches("REPEAT"), "Matcher must still work after repeated start()");
    }

    @ParameterizedTest(name = "caseSensitive={0}, canonEq={1} – input \"{3}\" matches={5}")
    @MethodSource("caseSensitivityProvider")
    void startWithVariousFlags(boolean caseSensitive, boolean canonEq, String regex, String input, boolean expectedMatch, boolean expectedStarted) {
        matcher.setName("paramMatcher");
        matcher.setRegex(regex);
        matcher.setCaseSensitive(caseSensitive);
        matcher.setCanonEq(canonEq);
        matcher.start();
        assertEquals(expectedStarted, matcher.isStarted(), "Started flag should reflect successful compilation");
        try {
            assertEquals(expectedMatch, matcher.matches(input), "Match result differs from expectation");
        } catch (Exception e) {
            fail("Unexpected exception during matches()", e);
        }
    }
}
