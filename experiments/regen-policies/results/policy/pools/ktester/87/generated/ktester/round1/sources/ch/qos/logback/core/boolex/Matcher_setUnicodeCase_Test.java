package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.List;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class Matcher_setUnicodeCase_Test {

    private Context context;

    private Matcher matcher;

    /**
     * Simple data holder representing a single setter invocation.
     */
    private static class SetterInvocation {

        // e.g. "unicodeCase", "caseSensitive", "canonEq"
        final String parameter;

        final boolean value;

        SetterInvocation(String parameter, boolean value) {
            this.parameter = parameter;
            this.value = value;
        }

        @Override
        public String toString() {
            return parameter + "=" + value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("unicodeCaseMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

    /**
     * Supplies the arguments for {@link #unicodeCaseFlagBehaviour(String, List, boolean)}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>a human‑readable description (used as the test name)</li>
     *   <li>a list of {@link SetterInvocation} describing the ordered calls</li>
     *   <li>the expected result of {@link Matcher#isUnicodeCase()}</li>
     * </ul>
     */
    private static Stream<Arguments> unicodeCaseFlagProvider() {
        return Stream.of(// Default behaviour – no setter called (already covered by defaultUnicodeCaseIsFalse)
        Arguments.of("Default behaviour (no setter)", List.of(), false), // Simple true / false cases
        Arguments.of("Set unicodeCase to true", List.of(new SetterInvocation("unicodeCase", true)), true), Arguments.of("Set unicodeCase to false", List.of(new SetterInvocation("unicodeCase", false)), false), // Toggle multiple times, final true
        Arguments.of("Toggle true → false → true (final true)", List.of(new SetterInvocation("unicodeCase", true), new SetterInvocation("unicodeCase", false), new SetterInvocation("unicodeCase", true)), true), // Toggle multiple times, final false
        Arguments.of("Toggle true → false → true → false (final false)", List.of(new SetterInvocation("unicodeCase", true), new SetterInvocation("unicodeCase", false), new SetterInvocation("unicodeCase", true), new SetterInvocation("unicodeCase", false)), false), // Repeated same value – true
        Arguments.of("Repeated true (true, true)", List.of(new SetterInvocation("unicodeCase", true), new SetterInvocation("unicodeCase", true)), true), // Repeated same value – false
        Arguments.of("Repeated false (false, false)", List.of(new SetterInvocation("unicodeCase", false), new SetterInvocation("unicodeCase", false)), false), // Interaction with other flags – caseSensitive first
        Arguments.of("caseSensitive true then unicodeCase true", List.of(new SetterInvocation("caseSensitive", true), new SetterInvocation("unicodeCase", true)), true), // Interaction with other flags – canonEq first
        Arguments.of("canonEq true then unicodeCase false", List.of(new SetterInvocation("canonEq", true), new SetterInvocation("unicodeCase", false)), false));
    }

    @Test
    void defaultUnicodeCaseIsFalse() {
        // By default the unicodeCase flag should be false
        assertFalse(matcher.isUnicodeCase(), "Unicode case flag should be false before any explicit setting");
    }

    @Test
    void setUnicodeCaseTrue() {
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "Unicode case flag should be true after calling setUnicodeCase(true)");
    }

    @Test
    void setUnicodeCaseFalseAfterTrue() {
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "Pre‑condition failed: flag should be true");
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase(), "Unicode case flag should be false after calling setUnicodeCase(false)");
    }

    /**
     * Verifies that the unicodeCase flag influences matching when combined with
     * case‑insensitive mode. The pattern contains the German sharp‑s (ß). With
     * {@code CASE_INSENSITIVE} alone the string "STRASSE" does not match, but when
     * {@code UNICODE_CASE} is also enabled it does.
     */
    @Test
    void unicodeCaseAffectsMatching() throws Exception {
        // Pattern containing a Unicode character that has a special case mapping
        matcher.setRegex("straße");
        // enable case‑insensitive matching
        matcher.setCaseSensitive(false);
        // enable Unicode‑aware case handling
        matcher.setUnicodeCase(true);
        matcher.start();
        // "STRASSE" should match "straße" only when UNICODE_CASE is active
        assertTrue(matcher.matches("STRASSE"), "Matcher should consider Unicode case folding when unicodeCase is true");
    }

    /**
     * Control test: without the unicodeCase flag the same pattern should *not*
     * match the upper‑case representation.
     */
    @Test
    void withoutUnicodeCaseMatchingFails() throws Exception {
        matcher.setRegex("straße");
        matcher.setCaseSensitive(false);
        // explicit false for clarity
        matcher.setUnicodeCase(false);
        matcher.start();
        assertFalse(matcher.matches("STRASSE"), "Matcher should NOT match when unicodeCase is false, even with case‑insensitive flag");
    }

    /**
     * Executes a sequence of setter calls (unicodeCase, caseSensitive,
     * canonEq) and verifies the final state reported by {@link Matcher#isUnicodeCase()}.
     *
     * The data for this test is supplied by {@link #unicodeCaseFlagProvider()}.
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("unicodeCaseFlagProvider")
    @DisplayName("UnicodeCase flag behaviour after a series of setter invocations")
    void unicodeCaseFlagBehaviour(String description, List<SetterInvocation> invocations, boolean expected) {
        // Apply each setter in the order defined by the test case
        for (SetterInvocation inv : invocations) {
            switch(inv.parameter) {
                case "unicodeCase":
                    matcher.setUnicodeCase(inv.value);
                    break;
                case "caseSensitive":
                    matcher.setCaseSensitive(inv.value);
                    break;
                case "canonEq":
                    matcher.setCanonEq(inv.value);
                    break;
                default:
                    fail("Unsupported parameter: " + inv.parameter);
            }
        }
        // Verify the final state of the unicodeCase flag
        assertEquals(expected, matcher.isUnicodeCase(), () -> "After invoking: " + invocations + " expected unicodeCase=" + expected);
    }
}
