package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_setCanonEq_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("canonEqMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

    @Test
    void shouldReturnTrueWhenCanonEqIsEnabled() {
        // default is false
        assertFalse(matcher.isCanonEq(), "canonEq should be false by default");
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "canonEq should be true after setting it to true");
    }

    @Test
    void shouldReturnFalseWhenCanonEqIsDisabled() {
        matcher.setCanonEq(false);
        assertFalse(matcher.isCanonEq(), "canonEq should be false after setting it to false");
    }

    @Test
    void shouldMatchUsingCanonicalEquivalenceWhenEnabled() throws Exception {
        // Regex uses decomposed form: 'e' + COMBINING ACUTE ACCENT (U+0301)
        String regexDecomposed = "e\u0301";
        // Input uses precomposed character: LATIN SMALL LETTER E WITH ACUTE (U+00E9)
        String inputPrecomposed = "\u00e9";
        matcher.setRegex(regexDecomposed);
        // enable canonical equivalence
        matcher.setCanonEq(true);
        matcher.start();
        assertTrue(matcher.matches(inputPrecomposed), "Matcher should treat decomposed and precomposed forms as equal when canonEq is true");
    }

    @Test
    void shouldNotMatchUsingCanonicalEquivalenceWhenDisabled() throws Exception {
        String regexDecomposed = "e\u0301";
        String inputPrecomposed = "\u00e9";
        matcher.setRegex(regexDecomposed);
        // canonical equivalence disabled (default)
        matcher.setCanonEq(false);
        matcher.start();
        assertFalse(matcher.matches(inputPrecomposed), "Matcher should not treat decomposed and precomposed forms as equal when canonEq is false");
    }

    /**
     * Verifies that calling {@code setCanonEq} with the same boolean value
     * multiple times leaves the internal state unchanged.
     *
     * @param first  the first value passed to {@code setCanonEq}
     * @param second the second (identical) value passed to {@code setCanonEq}
     * @param expected the expected result of {@link Matcher#isCanonEq()}
     */
    @ParameterizedTest(name = "[{index}] setCanonEq({0}) twice → isCanonEq()={2}")
    @CsvSource({ "true, true, true", "false, false, false" })
    void shouldMaintainStateWhenSetCanonEqCalledRepeatedly(boolean first, boolean second, boolean expected) {
        // First call – establish the state
        matcher.setCanonEq(first);
        assertEquals(first, matcher.isCanonEq(), "After first call, isCanonEq() should reflect the supplied value");
        // Second call with the same value – state must stay the same
        matcher.setCanonEq(second);
        assertEquals(expected, matcher.isCanonEq(), "After second identical call, isCanonEq() should remain unchanged");
    }
}