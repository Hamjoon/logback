package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.regex.PatternSyntaxException;
import java.util.function.Consumer;
// ----- static imports for Mockito verification helpers -----
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class Matcher_start_Test {

    private Context context;

    private Matcher matcher;

    /**
     * Simple data holder used by the parameterized test to describe a flag scenario.
     */
    private static class FlagScenario {

        final String description;

        final int expectedFlag;

        final Consumer<Matcher> applier;

        FlagScenario(String description, int expectedFlag, Consumer<Matcher> applier) {
            this.description = description;
            this.expectedFlag = expectedFlag;
            this.applier = applier;
        }

        void applyTo(Matcher matcher) {
            applier.accept(matcher);
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and Matcher for every test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        // The name is set by the individual test cases that need it
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no state leaks between tests
        matcher = null;
        context = null;
    }

    /**
     * Returns the compiled {@link Pattern} stored inside the matcher via reflection.
     *
     * @param m the matcher instance
     * @return the compiled Pattern, or {@code null} if the field is not set
     */
    private static Pattern getCompiledPattern(Matcher m) {
        try {
            Field f = Matcher.class.getDeclaredField("pattern");
            f.setAccessible(true);
            return (Pattern) f.get(m);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access private field 'pattern' via reflection", e);
            // unreachable
            return null;
        }
    }

    /**
     * Supplies flag scenarios for the parameterized test above.
     */
    static Stream<FlagScenario> flagScenarios() {
        return Stream.of(new FlagScenario("caseSensitive=false", Pattern.CASE_INSENSITIVE, m -> m.setCaseSensitive(false)), new FlagScenario("canonEq=true", Pattern.CANON_EQ, m -> m.setCanonEq(true)), new FlagScenario("unicodeCase=true", Pattern.UNICODE_CASE, m -> m.setUnicodeCase(true)));
    }

    @Test
    void startFailsWhenNameIsNull() {
        // GIVEN – matcher without a name (default is null)
        matcher.setRegex(".*");
        // WHEN
        matcher.start();
        // THEN – start flag must be false and matcher should not be usable
        assertFalse(matcher.isStarted(), "Matcher should not be started when name is null");
    }

    @Test
    void startSucceedsWithValidRegexAndName() {
        // GIVEN
        matcher.setName("validMatcher");
        matcher.setRegex(".*test.*");
        // WHEN
        matcher.start();
        // THEN
        assertTrue(matcher.isStarted(), "Matcher should be started with valid name and regex");
        assertDoesNotThrow(() -> {
            assertTrue(matcher.matches("test"));
            assertTrue(matcher.matches("xxxxtest"));
            assertTrue(matcher.matches("testxxxx"));
            assertTrue(matcher.matches("xxxxtestxxxx"));
        });
    }

    @Test
    void startWithCaseInsensitivePattern() {
        // GIVEN
        matcher.setName("ciMatcher");
        matcher.setRegex("test");
        // enable case‑insensitive mode
        matcher.setCaseSensitive(false);
        // WHEN
        matcher.start();
        // THEN
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertDoesNotThrow(() -> {
            assertTrue(matcher.matches("TEST"));
            assertTrue(matcher.matches("tEst"));
            assertTrue(matcher.matches("tESt"));
            assertTrue(matcher.matches("TesT"));
        });
    }

    @Test
    void startWithCaseSensitivePattern() {
        // GIVEN
        matcher.setName("csMatcher");
        matcher.setRegex("test");
        // explicit, but true is the default
        matcher.setCaseSensitive(true);
        // WHEN
        matcher.start();
        // THEN
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertDoesNotThrow(() -> {
            assertTrue(matcher.matches("test"));
            assertFalse(matcher.matches("TEST"));
            assertFalse(matcher.matches("tEst"));
            assertFalse(matcher.matches("tESt"));
            assertFalse(matcher.matches("TesT"));
        });
    }

    @Test
    void startFailsWhenRegexIsInvalid() {
        // GIVEN
        matcher.setName("badRegexMatcher");
        // malformed regex
        matcher.setRegex("[unclosed");
        // WHEN
        matcher.start();
        // THEN – start flag must remain false
        assertFalse(matcher.isStarted(), "Matcher should not be started when the regex cannot be compiled");
    }

    @Test
    void startValidRegexDefaultFlags_compilesWithZeroFlags() {
        // GIVEN – default flag values (caseSensitive=true, canonEq=false, unicodeCase=false)
        matcher.setName("defaultFlagMatcher");
        matcher.setRegex("abc");
        // WHEN
        matcher.start();
        // THEN
        assertTrue(matcher.isStarted(), "Matcher should be started with default flags");
        Pattern p = getCompiledPattern(matcher);
        assertNotNull(p, "Pattern should be compiled");
        assertEquals(0, p.flags(), "Pattern should be compiled with flag code 0");
    }

    @Test
    void startWithCanonEqFlag_compilesWithCanonEq() {
        // GIVEN
        matcher.setName("canonEqMatcher");
        // 'é' expressed as unicode escape
        matcher.setRegex("a\\u00E9");
        matcher.setCanonEq(true);
        // WHEN
        matcher.start();
        // THEN
        assertTrue(matcher.isStarted(), "Matcher should be started when canonEq is true");
        Pattern p = getCompiledPattern(matcher);
        assertNotNull(p);
        assertTrue((p.flags() & Pattern.CANON_EQ) != 0, "Pattern flags should contain Pattern.CANON_EQ");
    }

    @Test
    void startWithUnicodeCaseFlag_compilesWithUnicodeCase() {
        // GIVEN
        matcher.setName("unicodeCaseMatcher");
        // German sharp s, which has a special case mapping
        matcher.setRegex("ß");
        matcher.setUnicodeCase(true);
        // WHEN
        matcher.start();
        // THEN
        assertTrue(matcher.isStarted(), "Matcher should be started when unicodeCase is true");
        Pattern p = getCompiledPattern(matcher);
        assertNotNull(p);
        assertTrue((p.flags() & Pattern.UNICODE_CASE) != 0, "Pattern flags should contain Pattern.UNICODE_CASE");
    }

    @Test
    void startMultipleFlagsCombined_compilesWithAllFlags() {
        // GIVEN – enable all three optional flags
        matcher.setName("allFlagsMatcher");
        matcher.setRegex("test");
        matcher.setCaseSensitive(false);
        matcher.setCanonEq(true);
        matcher.setUnicodeCase(true);
        // WHEN
        matcher.start();
        // THEN
        assertTrue(matcher.isStarted(), "Matcher should be started with all flags enabled");
        Pattern p = getCompiledPattern(matcher);
        assertNotNull(p);
        int expected = Pattern.CASE_INSENSITIVE | Pattern.CANON_EQ | Pattern.UNICODE_CASE;
        assertEquals(expected, p.flags(), "Pattern should be compiled with CASE_INSENSITIVE | CANON_EQ | UNICODE_CASE");
    }

    @Test
    void startNullRegexPropagatesNullPointerException_andNotStarted() {
        // GIVEN – name is set, regex left null
        matcher.setName("nullRegexMatcher");
        matcher.setRegex(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> matcher.start(), "start() should propagate NullPointerException when regex is null");
        assertFalse(matcher.isStarted(), "Matcher should not be marked as started after NullPointerException");
    }

    /**
     * Parameterized test that checks each optional flag individually.
     *
     * The method supplies a stream of {@code FlagScenario} objects describing the flag to enable,
     * the expected flag constant, and a description for readability.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("flagScenarios")
    void startEachOptionalFlagIndividually(FlagScenario scenario) {
        // GIVEN – enable only the flag described by the scenario
        matcher.setName("singleFlagMatcher-" + scenario.description);
        matcher.setRegex("sample");
        scenario.applyTo(matcher);
        // WHEN
        matcher.start();
        // THEN
        assertTrue(matcher.isStarted(), "Matcher should be started when only " + scenario.description + " is enabled");
        Pattern p = getCompiledPattern(matcher);
        assertNotNull(p);
        assertTrue((p.flags() & scenario.expectedFlag) != 0, "Pattern flags should contain " + scenario.expectedFlag);
        // Ensure no other optional flags are set
        int optionalMask = Pattern.CASE_INSENSITIVE | Pattern.CANON_EQ | Pattern.UNICODE_CASE;
        int otherFlags = p.flags() & ~scenario.expectedFlag & optionalMask;
        assertEquals(0, otherFlags, "No other optional flags should be present besides " + scenario.description);
    }

    /**
     * Verify that an error is logged when the name is missing.
     *
     * This test uses a Mockito spy to intercept the {@code addError} call from {@link ContextAwareBase}.
     */
    @Test
    void startLogsErrorWhenNameIsNull() {
        // GIVEN – spy on the matcher to capture addError invocations
        Matcher spyMatcher = Mockito.spy(new Matcher());
        spyMatcher.setContext(context);
        // regex is valid, but name stays null
        spyMatcher.setRegex(".*");
        // WHEN
        spyMatcher.start();
        // THEN – verify that addError was called with the expected message
        verify(spyMatcher, times(1)).addError("All Matcher objects must be named");
        assertFalse(spyMatcher.isStarted(), "Matcher should not be started after missing name");
    }

    /**
     * Verify that an error is logged when the regex cannot be compiled.
     *
     * Again we use a spy to capture the {@code addError} call.
     */
    @Test
    void startLogsErrorWhenRegexIsInvalid() {
        // GIVEN
        Matcher spyMatcher = Mockito.spy(new Matcher());
        spyMatcher.setContext(context);
        spyMatcher.setName("invalidRegexMatcher");
        // malformed regex
        spyMatcher.setRegex("[unclosed");
        // WHEN
        spyMatcher.start();
        // THEN – the error message should contain the problematic regex
        verify(spyMatcher, times(1)).addError(eq("Failed to compile regex [" + spyMatcher.getRegex() + "]"), any(PatternSyntaxException.class));
        assertFalse(spyMatcher.isStarted(), "Matcher should not be started after regex compilation failure");
    }
}
