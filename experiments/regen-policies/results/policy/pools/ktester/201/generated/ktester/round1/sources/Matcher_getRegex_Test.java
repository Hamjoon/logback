package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Matcher_getRegex_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("regexGetterTest");
    }

    @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

    /**
     * Supplies arguments for {@link #parameterizedRegexTests(String, String, String)}.
     * Each entry mirrors a test‑case group from the JSON spec.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> regexProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("Simple literal regex", "abc", "abc"), org.junit.jupiter.params.provider.Arguments.of("Empty string regex", "", ""), org.junit.jupiter.params.provider.Arguments.of("Complex pattern with meta‑characters", "^\\d{3}-\\d{2}-\\d{4}$", "^\\d{3}-\\d{2}-\\d{4}$"), org.junit.jupiter.params.provider.Arguments.of("Whitespace‑only regex", "   ", "   "), org.junit.jupiter.params.provider.Arguments.of("Unicode characters in regex", "\u00E9\u6C49", "\u00E9\u6C49"), org.junit.jupiter.params.provider.Arguments.of("Escaped backslashes in pattern", "\\\\d+\\\\.\\\\d*", "\\\\d+\\\\.\\\\d*"), org.junit.jupiter.params.provider.Arguments.of("Regex containing line separator", "firstLine\nsecondLine", "firstLine\nsecondLine"));
    }

    @Test
    void getRegex_returnsNullWhenNotSet() {
        assertNull(matcher.getRegex(), "Matcher#getRegex() should return null if no regex has been set");
    }

    @Test
    void getRegex_returnsValueAfterSet() {
        String expected = ".*foo.*";
        matcher.setRegex(expected);
        assertEquals(expected, matcher.getRegex(), "Matcher#getRegex() should return the value that was set via setRegex()");
    }

    @Test
    void getRegex_isUnchangedAfterStart() {
        String regex = "test.*";
        matcher.setRegex(regex);
        // start may compile the pattern internally
        matcher.start();
        assertEquals(regex, matcher.getRegex(), "Matcher#getRegex() should retain the same value after start()");
    }

    @Test
    void getRegex_isUnchangedAfterStop() {
        String regex = "bar";
        matcher.setRegex(regex);
        matcher.start();
        matcher.stop();
        assertEquals(regex, matcher.getRegex(), "Matcher#getRegex() should retain the same value after stop()");
    }

    @Test
    void getRegex_reflectsLaterChanges() {
        matcher.setRegex("first");
        assertEquals("first", matcher.getRegex());
        matcher.setRegex("second");
        assertEquals("second", matcher.getRegex(), "Matcher#getRegex() should reflect the most recent value set");
    }

    @Test
    void getRegex_acceptsNullValue() {
        matcher.setRegex(null);
        assertNull(matcher.getRegex(), "Matcher#getRegex() should return null when setRegex(null) is called");
    }

    /**
     * Default state (no regex set)
     */
    @Test
    void defaultState_returnsNullWhenNotSet() {
        assertNull(matcher.getRegex(), "When no regex has been set, getRegex() should return null");
    }

    /**
     * Simple literal regex
     */
    @Test
    void simpleLiteralRegex_returnsExactValue() {
        String pattern = "abc";
        matcher.setRegex(pattern);
        assertEquals(pattern, matcher.getRegex(), "getRegex() must return the exact literal string that was set");
    }

    /**
     * Empty string regex
     */
    @Test
    void emptyStringRegex_returnsEmptyString() {
        matcher.setRegex("");
        assertEquals("", matcher.getRegex(), "An empty string set via setRegex(\"\") should be returned unchanged");
    }

    /**
     * Complex pattern with meta‑characters
     */
    @Test
    void complexPatternRegex_isReturnedUnchanged() {
        String complex = "^\\d{3}-\\d{2}-\\d{4}$";
        matcher.setRegex(complex);
        assertEquals(complex, matcher.getRegex(), "Complex regex patterns must be stored and returned verbatim");
    }

    /**
     * Whitespace‑only regex
     */
    @Test
    void whitespaceOnlyRegex_preservesSpaces() {
        String spaces = "   ";
        matcher.setRegex(spaces);
        assertEquals(spaces, matcher.getRegex(), "Whitespace‑only regex should preserve all space characters");
    }

    /**
     * Unicode characters in regex
     */
    @Test
    void unicodeCharactersRegex_isReturnedUnchanged() {
        // The literal string contains two Unicode characters: é (U+00E9) and 汉 (U+6C49)
        String unicode = "\u00E9\u6C49";
        matcher.setRegex(unicode);
        assertEquals(unicode, matcher.getRegex(), "Unicode characters must be stored and retrieved without alteration");
    }

    /**
     * Escaped backslashes in pattern
     */
    @Test
    void escapedBackslashesRegex_isStoredVerbatim() {
        // Java string literal for the regex \\d+\\.\\d*  (matches numbers like 12.34)
        String escaped = "\\\\d+\\\\.\\\\d*";
        matcher.setRegex(escaped);
        assertEquals(escaped, matcher.getRegex(), "Escaped backslashes should be preserved exactly as supplied");
    }

    /**
     * Regex containing line separator
     */
    @Test
    void regexContainingLineSeparator_preservesNewline() {
        String multiline = "firstLine\nsecondLine";
        matcher.setRegex(multiline);
        assertEquals(multiline, matcher.getRegex(), "Newline characters must be retained in the stored regex");
    }

    /**
     * Regex after lifecycle changes (start/stop)
     */
    @Test
    void regexAfterLifecycleChanges_isUnchanged() {
        String pattern = "[a-z]+";
        matcher.setRegex(pattern);
        // may compile the pattern internally
        matcher.start();
        matcher.stop();
        assertEquals(pattern, matcher.getRegex(), "The stored regex must remain unchanged after start() and stop()");
    }

    /**
     * Regex after repeated lifecycle cycles
     */
    @Test
    void regexAfterRepeatedLifecycleCycles_isUnchanged() {
        String pattern = "repeatCycle";
        matcher.setRegex(pattern);
        matcher.start();
        matcher.stop();
        matcher.start();
        matcher.stop();
        assertEquals(pattern, matcher.getRegex(), "Repeated start/stop cycles must not modify the stored regex");
    }

    /**
     * Regex overwritten
     */
    @Test
    void regexOverwritten_returnsMostRecentValue() {
        matcher.setRegex("oldPattern");
        matcher.setRegex("newPattern");
        assertEquals("newPattern", matcher.getRegex(), "The getter should reflect the most recent regex set via setRegex()");
    }

    /**
     * Null regex assignment
     */
    @Test
    void nullRegexAssignment_returnsNull() {
        matcher.setRegex(null);
        assertNull(matcher.getRegex(), "Setting a null regex must be stored as null and returned as such");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("regexProvider")
    void parameterizedRegexTests(String description, String setValue, String expected) {
        matcher.setRegex(setValue);
        assertEquals(expected, matcher.getRegex(), description);
    }
}
