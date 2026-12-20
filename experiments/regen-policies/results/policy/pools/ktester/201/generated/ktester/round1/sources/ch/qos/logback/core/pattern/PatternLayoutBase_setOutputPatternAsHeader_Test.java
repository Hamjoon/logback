package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class PatternLayoutBase_setOutputPatternAsHeader_Test {

    /**
     * Instance of a concrete {@code PatternLayoutBase} used in the tests.
     */
    private TestPatternLayout layout;

    /**
     * Simple concrete implementation of the abstract {@code PatternLayoutBase}.
     */
//     private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /**
         * No default converters are needed for these tests.
         */
//         @Override
//         protected Map<String, String> getDefaultConverterMap() {
//             return Collections.emptyMap();
//         }

        @Override
        public String getPattern() {
            // Use the protected field defined in PatternLayoutBase.
            return pattern;
        }

        @Override
        public String getPresentationHeader() {
            // Header content is irrelevant for the current tests.
            return "";
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            // No prefix needed.
            return "";
        }

        @Override
        protected void setContextForConverters(Converter<Object> head) {
            // No context handling required for these tests.
        }

        @Override
        protected String writeLoopOnConverters(Object event) {
            // No conversion needed.
            return "";
        }

        @Override
        public void start() {
            // No start‑up logic required.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        layout = null;
    }

    /**
     * Data provider for {@link #flagStateAfterSequence(List, boolean)}.
     *
     * <p>Each {@code Arguments} instance contains:</p>
     * <ul>
     *   <li>A {@link List} of Boolean values representing successive calls to
     *       {@code setOutputPatternAsHeader}.</li>
     *   <li>The expected result of {@code isOutputPatternAsHeader()} after the last call.</li>
     * </ul>
     */
    private static Stream<Arguments> provideFlagSequences() {
        return Stream.of(// No calls – default value (false)
        Arguments.of(Collections.emptyList(), false), // Single‑call cases
        Arguments.of(List.of(true), true), Arguments.of(List.of(false), false), // Two‑call sequences demonstrating overwrite behaviour
        Arguments.of(List.of(true, false), false), Arguments.of(List.of(false, true), true), // Idempotent true
        Arguments.of(List.of(true, true), true), // Idempotent false
        Arguments.of(List.of(false, false), false));
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(true) should enable the header flag")
    void shouldEnableHeaderWhenTrue() {
        // given
        assertFalse(layout.isOutputPatternAsHeader(), "Pre‑condition: header flag must be false by default");
        // when
        layout.setOutputPatternAsHeader(true);
        // then
        assertTrue(layout.isOutputPatternAsHeader(), "Header flag should be true after setting it to true");
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(false) should disable the header flag")
    void shouldDisableHeaderWhenFalse() {
        // given
        // ensure it starts as true
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "Pre‑condition: header flag must be true before resetting to false");
        // when
        layout.setOutputPatternAsHeader(false);
        // then
        assertFalse(layout.isOutputPatternAsHeader(), "Header flag should be false after setting it to false");
    }

    /**
     * Verify the default state of the flag immediately after construction.
     */
    @Test
    @DisplayName("Default flag value should be false")
    void defaultFlagIsFalse() {
        assertFalse(layout.isOutputPatternAsHeader(), "Newly created layout must have outputPatternAsHeader == false");
    }

    /**
     * Parameterised test that exercises a series of setter calls and checks the final flag
     * state.  The data provider mirrors the JSON test cases supplied in the task description.
     */
    @ParameterizedTest(name = "[{index}] calls={0} ⇒ expected={1}")
    @MethodSource("provideFlagSequences")
    @DisplayName("Multiple calls should produce the expected final flag state")
    void flagStateAfterSequence(List<Boolean> calls, boolean expectedFinalState) {
        // Apply each call in order.
        for (boolean value : calls) {
            layout.setOutputPatternAsHeader(value);
        }
        // Verify the final state matches the expectation.
        assertEquals(expectedFinalState, layout.isOutputPatternAsHeader(), () -> String.format("After calls %s expected flag=%s", calls, expectedFinalState));
    }
}