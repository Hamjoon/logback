package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_setUnicodeCase_Test {

    private Context context;

    private Matcher matcher;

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
     * Data for the "setUnicodeCase" group.
     */
    private static Stream<Arguments> setUnicodeCaseProvider() {
        return Stream.of(// default value – no setter call
        Arguments.of(List.of(), false, "Verify the default value of the unicodeCase flag is false before any setter call."), // single true
        Arguments.of(List.of(true), true, "After calling setUnicodeCase(true), isUnicodeCase() should return true."), // single false (after a previous true – simulated by calling true then false)
        Arguments.of(List.of(true, false), false, "After calling setUnicodeCase(false) (when the flag was previously true), isUnicodeCase() should return false."), // true twice – idempotent
        Arguments.of(List.of(true, true), true, "Calling setUnicodeCase(true) twice should leave the flag true; the second call is idempotent."), // false twice – idempotent
        Arguments.of(List.of(false, false), false, "Calling setUnicodeCase(false) twice should keep the flag false; the second call is idempotent."));
    }

    /**
     * Data for the "setUnicodeCaseAdditional" group.
     */
    private static Stream<Arguments> setUnicodeCaseAdditionalProvider() {
        return Stream.of(// false -> true
        Arguments.of(List.of(false, true), true, "Toggle from false (default) to true; the final flag value should be true."), // true -> false -> true
        Arguments.of(List.of(true, false, true), true, "Multiple alternating calls (true → false → true) leave the flag true."), // after start()
        Arguments.of(List.of(true), true, "After matcher.start() (i.e., after the component is started), setting unicodeCase to true should be reflected by isUnicodeCase()."), // true then false
        Arguments.of(List.of(true, false), false, "Set to true then immediately to false; ensures the last call overrides the previous value."), // ensure caseSensitive unchanged
        Arguments.of(List.of(true), true, "Verify that changing unicodeCase does not affect the default caseSensitive flag (which remains its default value)."));
    }

    @Test
    void defaultUnicodeCaseIsFalse() {
        assertFalse(matcher.isUnicodeCase(), "Unicode case flag should be false by default");
    }

    @Test
    void setUnicodeCaseTrue() {
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "Unicode case flag should be true after setting it to true");
    }

    @Test
    void setUnicodeCaseTrueThenFalse() {
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "Flag should be true after first set");
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase(), "Flag should be false after resetting to false");
    }

    /**
     * Verify that the unicodeCase flag influences matching for non‑ASCII characters
     * when case‑insensitive matching is requested.
     *
     * The word "café" contains the non‑ASCII character 'é'. With
     * {@code setCaseSensitive(false)} alone the matcher should *not* match the
     * uppercase version "CAFÉ". When {@code setUnicodeCase(true)} is also enabled,
     * the matcher must treat the characters case‑insensitively according to Unicode
     * rules and therefore match.
     */
    @Test
    void unicodeCaseAffectsMatchingForUnicodeCharacters() throws Exception {
        // Matcher without Unicode case – should fail to match "CAFÉ"
        matcher.setRegex("café");
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(false);
        matcher.start();
        assertFalse(matcher.matches("CAFÉ"), "Without Unicode case the matcher should not match \"CAFÉ\"");
        // Reset matcher state for a clean start
        matcher.stop();
        // Matcher with Unicode case – should succeed
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.matches("CAFÉ"), "With Unicode case enabled the matcher should match \"CAFÉ\"");
    }

    /**
     * Test the basic behaviour of {@code setUnicodeCase} – setting the flag
     * multiple times and checking the final state.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("setUnicodeCaseProvider")
    void setUnicodeCase_BasicBehaviour(List<Boolean> inputs, boolean expected, String description) {
        // Apply the sequence of setter calls
        inputs.forEach(matcher::setUnicodeCase);
        // Verify the final flag state matches the expectation
        assertEquals(expected, matcher.isUnicodeCase(), description);
    }

    /**
     * Additional scenarios that involve toggling, interaction with {@code start()},
     * and ensuring unrelated flags remain untouched.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("setUnicodeCaseAdditionalProvider")
    void setUnicodeCase_AdditionalScenarios(List<Boolean> inputs, boolean expected, String description) {
        // Apply the sequence of setter calls
        inputs.forEach(matcher::setUnicodeCase);
        // The core expectation – final unicodeCase flag value
        assertEquals(expected, matcher.isUnicodeCase(), "UnicodeCase flag: " + description);
        // Specific additional checks based on the description
        if (description.contains("does not affect the default caseSensitive flag")) {
            // The default for caseSensitive in Matcher is true (case‑sensitive)
            assertTrue(matcher.isCaseSensitive(), "Changing unicodeCase must not modify the caseSensitive flag");
        }
        if (description.contains("after matcher.start()")) {
            // Ensure that the component can be started before the flag is set
            // should not throw
            matcher.start();
            // After start, the flag should still reflect the last setter call
            assertEquals(expected, matcher.isUnicodeCase(), "Flag must retain its value after start()");
        }
    }
}