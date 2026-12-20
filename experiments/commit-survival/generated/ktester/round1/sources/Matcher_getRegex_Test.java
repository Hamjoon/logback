package ch.qos.logback.core.boolex;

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
class Matcher_getRegex_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("matcherUnderTest");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        matcher = null;
        context = null;
    }

    private static Stream<Arguments> provideSingleRegexValues() {
        return Stream.of(// empty string
        Arguments.of("", ""), // typical regex with escaped characters
        Arguments.of("[a-z]+\\d{3}", "[a-z]+\\d{3}"), // anchored regex with quantifier
        Arguments.of("^\\w{5,10}$", "^\\w{5,10}$"), // null reset (explicit null reference)
        Arguments.of(null, null), // whitespace preserving
        Arguments.of("  abc  ", "  abc  "), // escaped backslashes (literal "\\d+")
        Arguments.of("\\\\d+", "\\\\d+"), // unicode characters
        Arguments.of("π+δ*", "π+δ*"));
    }

    @Test
    void regexShouldBeNullWhenNotSet() {
        // GIVEN – a freshly created Matcher (setUp already did this)
        // WHEN – we query the regex without ever setting it
        String actual = matcher.getRegex();
        // THEN – the result must be null (default field value)
        assertNull(actual, "Regex should be null before any call to setRegex()");
    }

    @Test
    void regexShouldReturnValueSetViaSetter() {
        // GIVEN
        String expected = ".*test.*";
        matcher.setRegex(expected);
        // WHEN
        String actual = matcher.getRegex();
        // THEN
        assertEquals(expected, actual, "Getter should return the exact value supplied to the setter");
    }

    @Test
    void regexRemainsUnchangedAfterStartAndStop() {
        // GIVEN
        String expected = "testPattern";
        matcher.setRegex(expected);
        // start may compile the pattern internally
        matcher.start();
        // WHEN
        String afterStart = matcher.getRegex();
        matcher.stop();
        String afterStop = matcher.getRegex();
        // THEN
        assertEquals(expected, afterStart, "Regex should stay the same after start()");
        assertEquals(expected, afterStop, "Regex should stay the same after stop()");
    }

    @Test
    void regexCanBeResetToAnotherValue() {
        // GIVEN first value
        matcher.setRegex("first");
        assertEquals("first", matcher.getRegex());
        // WHEN we change it
        matcher.setRegex("second");
        // THEN the getter reflects the new value
        assertEquals("second", matcher.getRegex());
    }

    @Test
    void regexUnchangedWhenFlagsAreModified() {
        // GIVEN a known regex
        String expected = "[a-z]+\\d{3}";
        matcher.setRegex(expected);
        // WHEN we toggle various flags (these should not affect the stored regex)
        matcher.setCaseSensitive(false);
        matcher.setCanonEq(true);
        matcher.setUnicodeCase(true);
        // THEN the regex remains exactly as set before
        assertEquals(expected, matcher.getRegex(), "Changing unrelated flags must not modify the stored regex");
    }

    @Test
    void getRegexOnNullMatcherThrowsNullPointerException() {
        Matcher nullMatcher = null;
        assertThrows(NullPointerException.class, () -> {
            // This line should throw NPE because the reference is null
            nullMatcher.getRegex();
        }, "Calling getRegex() on a null Matcher reference must throw NullPointerException");
    }
}
