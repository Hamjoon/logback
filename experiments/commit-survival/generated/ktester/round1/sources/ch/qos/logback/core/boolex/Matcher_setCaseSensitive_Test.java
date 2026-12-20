package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_setCaseSensitive_Test {

    private Context context;

    private Matcher matcher;

    /**
     * Group: setCaseSensitive – basic getter verification
     */
    @Nested
    class BasicFlagTests {

        @Test
        @DisplayName("Default case‑sensitivity flag is true before any setter invocation")
        void defaultFlagIsTrue() {
            // No setter called yet – the field is initialised to true
            assertTrue(matcher.isCaseSensitive(), "Matcher should be case‑sensitive by default");
        }

        @Test
        @DisplayName("After setCaseSensitive(false) the flag becomes false")
        void setFalseMakesFlagFalse() {
            matcher.setCaseSensitive(false);
            assertFalse(matcher.isCaseSensitive(), "Matcher should report case‑insensitive after setCaseSensitive(false)");
        }

        @Test
        @DisplayName("After setCaseSensitive(true) the flag becomes true")
        void setTrueMakesFlagTrue() {
            // first set to false to ensure state change is observable
            matcher.setCaseSensitive(false);
            matcher.setCaseSensitive(true);
            assertTrue(matcher.isCaseSensitive(), "Matcher should report case‑sensitive after setCaseSensitive(true)");
        }
    }

    /**
     * Group: setCaseSensitive_extended – edge‑case and interaction tests
     */
    @Nested
    class ExtendedFlagTests {

        @Test
        @DisplayName("Calling start() then setCaseSensitive(true) keeps flag true")
        void startThenSetTrueKeepsTrue() {
            // lifecycle start – should not touch the flag
            matcher.start();
            // explicit set
            matcher.setCaseSensitive(true);
            assertTrue(matcher.isCaseSensitive(), "Flag must remain true after start() and setCaseSensitive(true)");
        }

        @Test
        @DisplayName("Calling setCaseSensitive(false) twice is idempotent")
        void doubleSetFalseIsIdempotent() {
            matcher.setCaseSensitive(false);
            // second call – no side‑effects expected
            matcher.setCaseSensitive(false);
            assertFalse(matcher.isCaseSensitive(), "Flag should stay false after setting false twice");
        }

        @Test
        @DisplayName("Toggle flag three times – final state true")
        void tripleToggleEndsTrue() {
            // 1st toggle
            matcher.setCaseSensitive(false);
            // 2nd toggle
            matcher.setCaseSensitive(true);
            // 3rd (no change)
            matcher.setCaseSensitive(true);
            assertTrue(matcher.isCaseSensitive(), "After false → true → true sequence, final flag must be true");
        }

        @Test
        @DisplayName("Unicode case flag stays true when case‑sensitive flag is changed")
        void unicodeCaseUnchangedByCaseSensitive() {
            // enable Unicode handling
            matcher.setUnicodeCase(true);
            // change case‑sensitivity
            matcher.setCaseSensitive(false);
            assertFalse(matcher.isCaseSensitive(), "Case‑sensitive flag should be false after explicit set");
            assertTrue(matcher.isUnicodeCase(), "Unicode case flag must remain true and be unaffected by setCaseSensitive");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher instance for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        matcher = null;
        context = null;
    }

    /**
     * Supplies toggle sequences used by {@link #toggleSequence(boolean[], boolean)}
     */
    private static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(// false → true → true => true
        Arguments.of(new boolean[] { false, true, true }, true), // false → false => false
        Arguments.of(new boolean[] { false, false }, false), // true (no change) => true
        Arguments.of(new boolean[] { true }, true));
    }

    @Test
    void shouldMatchWhenCaseInsensitive() throws Exception {
        matcher.setRegex("test");
        // the method under test
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("tEst"));
        assertTrue(matcher.matches("tESt"));
        assertTrue(matcher.matches("TesT"));
    }

    @Test
    void shouldNotMatchWhenCaseSensitive() throws Exception {
        matcher.setRegex("test");
        // the method under test
        matcher.setCaseSensitive(true);
        matcher.start();
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertFalse(matcher.matches("tESt"));
        assertFalse(matcher.matches("TesT"));
    }

    @Test
    void defaultIsCaseSensitive() throws Exception {
        // By default Matcher is case‑sensitive (see field initialization)
        matcher.setRegex("test");
        // do NOT call setCaseSensitive – we rely on the default value
        matcher.start();
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertTrue(matcher.matches("test"));
    }

    /* -------------------------------------------------
     *  Parameterised test for the basic three‑step toggle
     * ------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setCaseSensitive({0}) → expected {1}")
    @MethodSource("toggleSequenceProvider")
    void toggleSequence(boolean[] toggles, boolean expected) {
        // Apply the sequence of toggles
        for (boolean flag : toggles) {
            matcher.setCaseSensitive(flag);
        }
        assertEquals(expected, matcher.isCaseSensitive(), "Final flag after applying sequence does not match expectation");
    }
}