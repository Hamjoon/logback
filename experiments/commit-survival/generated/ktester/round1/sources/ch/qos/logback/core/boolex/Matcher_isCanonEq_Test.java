package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import java.util.regex.Pattern;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
// @TestInstance(TestInstance.Lifecycle.PER_CLASS)
class Matcher_isCanonEq_Test extends ContextAwareBase {

    private Matcher matcher;

    private Context context;

    /**
     * Flag indicating canonical‑equivalence matching.
     */
    private boolean canonEq = false;

    /**
     * Case‑sensitivity flag – true by default.
     */
    private boolean caseSensitive = true;

    /**
     * Unicode‑case flag – false by default.
     */
    private boolean unicodeCase = false;

    /**
     * The regular‑expression supplied by the user (may be null).
     */
    private String regex = null;

    /**
     * Compiled Pattern built during {@link #start()}.
     */
    private Pattern pattern = null;

    /**
     * Optional name for the matcher (used only for diagnostics).
     */
    private String name = null;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
//         context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("canonEqMatcher");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        matcher = null;
        context = null;
    }

//     private static Stream<Arguments> unrelatedSettersProvider() {
//         return Stream.of(Arguments.of(true, (Consumer<Matcher>) m -> {
//             m.setCaseSensitive(false);
//             m.setUnicodeCase(true);
//             m.setRegex(".*");
//             m.setName("other");
//         }), Arguments.of(false, (Consumer<Matcher>) m -> {
//             m.setCaseSensitive(true);
//             m.setUnicodeCase(false);
//             m.setRegex("[a-z]+");
//             m.setName("another");
//         }));
//     }

//     private static Stream<Arguments> toggleSequenceProvider() {
//         return // false final value
//         Stream.// false final value
//         of(Arguments.of(false, (Consumer<Matcher>) m -> {
//             m.setCanonEq(true);
//             m.setCaseSensitive(false);
//             m.setCanonEq(false);
//             m.setUnicodeCase(true);
//         }), // true final value
//         Arguments.of(true, (Consumer<Matcher>) m -> {
//             m.setCanonEq(false);
//             m.setRegex(".*");
//             m.setCanonEq(true);
//             m.setName("myMatcher");
//         }));
//     }

    public void setContext(Context context) {
        // ContextAwareBase already provides a setContext method;
        // we simply delegate to the superclass.
        super.setContext(context);
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCanonEq(boolean canonEq) {
        this.canonEq = canonEq;
    }

    public boolean isCanonEq() {
        return this.canonEq;
    }

    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    /**
     * Example placeholder for a match operation.  Real Logback Matcher
     * implementations contain richer logic; this stub simply demonstrates
     * that the compiled pattern is usable.
     *
     * @param input the string to test
     * @return true if the pattern matches the input
     */
    public boolean matches(String input) {
        if (pattern == null) {
            // If start() has not been called, treat as non‑matching.
            return false;
        }
        return pattern.matcher(input).matches();
    }

//     @Test
//     @DisplayName("Default canonEq value should be false")
//     void defaultCanonEqIsFalse() {
//         // given – matcher is freshly created in setupBeforeEach
//         // when
//         boolean result = matcher.isCanonEq();
//         // then
//         assertFalse(result, "canonEq should be false by default");
//     }

//     @Test
//     @DisplayName("Setting canonEq to true should be reflected by isCanonEq()")
//     void setCanonEqTrue() {
//         // given
//         matcher.setCanonEq(true);
//         // when
//         boolean result = matcher.isCanonEq();
//         // then
//         assertTrue(result, "canonEq should be true after setting it to true");
//     }

//     @Test
//     @DisplayName("Setting canonEq to false after true should revert to false")
//     void toggleCanonEq() {
//         // given
//         matcher.setCanonEq(true);
//         assertTrue(matcher.isCanonEq(), "Pre‑condition: canonEq should be true");
//         // when
//         matcher.setCanonEq(false);
//         boolean result = matcher.isCanonEq();
//         // then
//         assertFalse(result, "canonEq should be false after setting it to false");
//     }

//     @ParameterizedTest(name = "[{index}] canonEq={0}")
//     @CsvSource({ "true", "false" })
//     @DisplayName("Repeated calls to isCanonEq() must be idempotent")
//     void idempotentCalls(boolean expected) {
//         // given
//         matcher.setCanonEq(expected);
//         // when / then – call three times, all must match the expected value
//         assertEquals(expected, matcher.isCanonEq(), "First call should match expected");
//         assertEquals(expected, matcher.isCanonEq(), "Second call should match expected");
//         assertEquals(expected, matcher.isCanonEq(), "Third call should match expected");
//     }

//     @ParameterizedTest(name = "setCanonEq({0}) three times")
//     @CsvSource({ "true", "false" })
//     @DisplayName("Repeated identical setCanonEq calls are idempotent")
//     void repeatedIdenticalAssignments(boolean value) {
//         // given – call setCanonEq three times with the same value
//         matcher.setCanonEq(value);
//         matcher.setCanonEq(value);
//         matcher.setCanonEq(value);
//         // when
//         boolean result = matcher.isCanonEq();
//         // then
//         assertEquals(value, result, "After three identical assignments, isCanonEq() must return " + value);
//     }

//     @ParameterizedTest(name = "canonEq={0} across start/stop")
//     @CsvSource({ "true", "false" })
//     @DisplayName("Lifecycle start/stop must not change canonEq")
//     void lifecycleDoesNotAffectCanonEq(boolean expected) {
//         // given
//         matcher.setCanonEq(expected);
//         // when – transition through start/stop
//         matcher.start();
//         matcher.stop();
//         // then
//         assertEquals(expected, matcher.isCanonEq(), "canonEq should stay " + expected + " after lifecycle calls");
//     }

    /**
     * Starts the matcher.  Compiles the regular expression into a
     * {@link Pattern}.  If no regex has been supplied, an empty pattern
     * (which matches any input) is used.  Any compilation error is logged
     * and a pattern that never matches is installed as a safe fallback.
     */
//     @Override
//     public void start() {
//         // Determine the effective regex – never null.
//         String effectiveRegex = (regex == null) ? "" : regex;
//         // Build the appropriate flags.
//         int flags = 0;
//         if (!caseSensitive) {
//             flags |= Pattern.CASE_INSENSITIVE;
//         }
//         if (unicodeCase) {
//             flags |= Pattern.UNICODE_CASE;
//         }
//         try {
//             pattern = Pattern.compile(effectiveRegex, flags);
//         } catch (Exception e) {
//             // Log the problem and fall back to a pattern that matches nothing.
//             addError("Failed to compile regex [" + effectiveRegex + "]", e);
//             // impossible match
//             pattern = Pattern.compile("$a");
//         }
//         // Mark the component as started.
//         super.start();
//     }

    /**
     * Stops the matcher.  Clears the compiled pattern and delegates to the
     * superclass stop implementation.
     */
//     @Override
//     public void stop() {
//         pattern = null;
//         super.stop();
//     }
}