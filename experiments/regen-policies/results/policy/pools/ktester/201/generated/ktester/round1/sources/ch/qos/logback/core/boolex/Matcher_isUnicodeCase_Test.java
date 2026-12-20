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
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Matcher_isUnicodeCase_Test {

    private static Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and Matcher for each test.
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("unicodeCaseMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps GC and mirrors the original test style.
        matcher = null;
        context = null;
    }

    /**
     * Provides sequences of setUnicodeCase calls and the expected final result.
     * The only sequence required by the current test data is:
     * true → false → true → false → expected false.
     */
    private static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(Arguments.of(List.of(true, false, true, false), false));
    }

    @Test
    void defaultUnicodeCaseIsFalse() {
        // Given: a newly created Matcher (no explicit call to setUnicodeCase)
        // When: we query the unicodeCase flag
        boolean result = matcher.isUnicodeCase();
        // Then: the default should be false
        assertFalse(result, "unicodeCase should be false by default");
    }

    @Test
    void setUnicodeCaseToTrueReturnsTrue() {
        // Given: a Matcher where unicodeCase is set to true
        matcher.setUnicodeCase(true);
        // When: we query the flag
        boolean result = matcher.isUnicodeCase();
        // Then: it should reflect the value we set
        assertTrue(result, "unicodeCase should be true after setUnicodeCase(true)");
    }

    @Test
    void setUnicodeCaseToFalseAfterTrueReturnsFalse() {
        // Given: a Matcher where unicodeCase is first set to true then to false
        matcher.setUnicodeCase(true);
        matcher.setUnicodeCase(false);
        // When: we query the flag
        boolean result = matcher.isUnicodeCase();
        // Then: it should be false
        assertFalse(result, "unicodeCase should be false after setUnicodeCase(false)");
    }

    /* ----------------------------------------------------------------------
     *  Group: Set UnicodeCase to false explicitly
     * ---------------------------------------------------------------------- */
    @Test
    void setUnicodeCaseToFalseExplicitlyReturnsFalse() {
        // Explicitly set the flag to false on a fresh Matcher.
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase(), "unicodeCase should remain false after setUnicodeCase(false)");
    }

    /* ----------------------------------------------------------------------
     *  Group: Set UnicodeCase back to false
     * ---------------------------------------------------------------------- */
    @Test
    void setUnicodeCaseBackToFalseAfterTrueReturnsFalse() {
        // Same scenario as the previous group – ensures the flag can be toggled back.
        matcher.setUnicodeCase(true);
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase(), "unicodeCase should be false after toggling back to false");
    }

    /* ----------------------------------------------------------------------
     *  Group: Toggle UnicodeCase multiple times
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => sequence={0}, expected={1}")
    @MethodSource("toggleSequenceProvider")
    void toggleUnicodeCaseMultipleTimes(List<Boolean> sequence, boolean expected) {
        // Apply each value in the sequence via setUnicodeCase, then assert final state.
        for (Boolean value : sequence) {
            matcher.setUnicodeCase(value);
        }
        assertEquals(expected, matcher.isUnicodeCase(), () -> "After applying sequence " + sequence + " the expected unicodeCase is " + expected);
    }
}
