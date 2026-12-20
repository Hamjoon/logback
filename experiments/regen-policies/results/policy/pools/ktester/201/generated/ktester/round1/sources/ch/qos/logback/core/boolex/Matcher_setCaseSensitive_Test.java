package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class Matcher_setCaseSensitive_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test.
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references.
        matcher = null;
        context = null;
    }

    @Test
    void caseInsensitiveMatchingShouldSucceedWhenCaseSensitiveIsFalse() throws Exception {
        // given
        matcher.setRegex("test");
        matcher.setCaseSensitive(false);
        matcher.start();
        // then
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("tEst"));
        assertTrue(matcher.matches("tESt"));
        assertTrue(matcher.matches("TesT"));
    }

    @Test
    void caseSensitiveMatchingShouldFailWhenCaseSensitiveIsTrue() throws Exception {
        // given
        matcher.setRegex("test");
        matcher.setCaseSensitive(true);
        matcher.start();
        // then
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertFalse(matcher.matches("tESt"));
        assertFalse(matcher.matches("TesT"));
    }

    @Test
    void defaultCaseSensitiveIsTrue() throws Exception {
        // given
        matcher.setRegex("test");
        // do not call setCaseSensitive – default is true
        matcher.start();
        // then
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertFalse(matcher.matches("tESt"));
        assertFalse(matcher.matches("TesT"));
        // positive control
        assertTrue(matcher.matches("test"));
    }

    @Test
    void isCaseSensitiveReflectsValueSetBySetter() {
        // when: set to false
        matcher.setCaseSensitive(false);
        // then: getter must return false
        assertFalse(matcher.isCaseSensitive(), "isCaseSensitive() should return false after setCaseSensitive(false)");
        // when: set to true
        matcher.setCaseSensitive(true);
        // then: getter must return true
        assertTrue(matcher.isCaseSensitive(), "isCaseSensitive() should return true after setCaseSensitive(true)");
    }

    @Test
    void privateCaseSensitiveFieldIsUpdatedViaReflection() throws Exception {
        // given
        matcher.setCaseSensitive(false);
        // when: read the private field via reflection
        Field field = Matcher.class.getDeclaredField("caseSensitive");
        field.setAccessible(true);
        boolean fieldValue = (boolean) field.get(matcher);
        // then: the field value must match what we set
        assertFalse(fieldValue, "The private field 'caseSensitive' should be false after calling setCaseSensitive(false)");
        // repeat for true
        matcher.setCaseSensitive(true);
        fieldValue = (boolean) field.get(matcher);
        assertTrue(fieldValue, "The private field 'caseSensitive' should be true after calling setCaseSensitive(true)");
    }

    @Test
    void togglingCaseSensitiveAfterStartAffectsSubsequentMatches() throws Exception {
        // Initialise matcher with a simple regex.
        matcher.setRegex("abc");
        // default caseSensitive = true
        matcher.start();
        // Baseline: exact case matches, different case does not.
        assertTrue(matcher.matches("abc"));
        assertFalse(matcher.matches("ABC"));
        // Toggle to case‑insensitive.
        matcher.setCaseSensitive(false);
        assertTrue(matcher.matches("ABC"));
        assertTrue(matcher.matches("AbC"));
        assertTrue(matcher.matches("aBc"));
        // Toggle back to case‑sensitive.
        matcher.setCaseSensitive(true);
        assertTrue(matcher.matches("abc"));
        assertFalse(matcher.matches("ABC"));
    }

    /**
     * Parameterized test that runs the same set of inputs for both
     * case‑sensitive and case‑insensitive configurations.
     *
     * @param caseSensitive the flag to set before matching
     * @param input the string to test against the regex "log"
     * @param expected whether the match should succeed
     */
    @ParameterizedTest(name = "[{index}] caseSensitive={0}, input=''{1}'' → expected={2}")
    @CsvSource({ // caseSensitive = true
    "true, log, true", "true, LOG, false", "true, LoG, false", // caseSensitive = false
    "false, log, true", "false, LOG, true", "false, LoG, true" })
    void parameterizedMatchingBasedOnCaseSensitiveFlag(boolean caseSensitive, String input, boolean expected) throws Exception {
        matcher.setRegex("log");
        matcher.setCaseSensitive(caseSensitive);
        matcher.start();
        if (expected) {
            assertTrue(matcher.matches(input), () -> String.format("Expected match for caseSensitive=%s with input='%s'", caseSensitive, input));
        } else {
            assertFalse(matcher.matches(input), () -> String.format("Expected NOT match for caseSensitive=%s with input='%s'", caseSensitive, input));
        }
    }
}
