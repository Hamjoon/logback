package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class PatternLayoutBase_setOutputPatternAsHeader_Test {

    private TestPatternLayout layout;

    /**
     * Concrete subclass used only for testing the protected members of PatternLayoutBase.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // The real implementation is irrelevant for the tests of setOutputPatternAsHeader.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // Minimal stub implementation – the actual layout content is not needed for these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        layout = null;
    }

    /**
     * Supplies the test data for {@link #setOutputPatternAsHeader_parameterized(List, boolean, String)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a list of boolean values to pass to {@code setOutputPatternAsHeader} sequentially,</li>
     *   <li>the expected final state returned by {@code isOutputPatternAsHeader()},</li>
     *   <li>a description used as the display name of the test case.</li>
     * </ul>
     */
    private static Stream<Arguments> outputPatternHeaderProvider() {
        return Stream.of(// group: setOutputPatternAsHeader - basic behavior
        Arguments.of(Collections.emptyList(), false, "default value is false before any setter call"), Arguments.of(Collections.singletonList(true), true, "after setOutputPatternAsHeader(true) the flag is true"), Arguments.of(Collections.singletonList(false), false, "after setOutputPatternAsHeader(false) the flag is false"), Arguments.of(Arrays.asList(true, false), false, "toggle true then false → final false"), // group: setOutputPatternAsHeader - idempotent true
        Arguments.of(Arrays.asList(true, true), true, "calling setOutputPatternAsHeader(true) twice leaves flag true"));
    }

    @Test
    void defaultOutputPatternAsHeaderIsFalse() {
        // GIVEN a freshly created layout (setup in @BeforeEach)
        // THEN the default value must be false
        assertFalse(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be false by default");
    }

    @Test
    void setOutputPatternAsHeaderTrue() {
        // GIVEN a layout with default state
        // WHEN we enable the header flag
        layout.setOutputPatternAsHeader(true);
        // THEN the flag should be true
        assertTrue(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after setting to true");
    }

    @Test
    void setOutputPatternAsHeaderFalse() {
        // GIVEN a layout where the flag has been set to true
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "pre‑condition failed");
        // WHEN we disable the header flag
        layout.setOutputPatternAsHeader(false);
        // THEN the flag should be false again
        assertFalse(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after setting to false");
    }

    @Test
    void toggleOutputPatternAsHeaderMultipleTimes() {
        // GIVEN a layout with default false
        assertFalse(layout.isOutputPatternAsHeader());
        // WHEN toggling the flag several times
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader());
        layout.setOutputPatternAsHeader(false);
        assertFalse(layout.isOutputPatternAsHeader());
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("outputPatternHeaderProvider")
    void setOutputPatternAsHeader_parameterized(List<Boolean> calls, boolean expected, String description) {
        // Apply each call in the order they appear in the list.
        for (Boolean value : calls) {
            layout.setOutputPatternAsHeader(value);
        }
        // Verify the final state matches the expectation.
        assertEquals(expected, layout.isOutputPatternAsHeader(), () -> "Unexpected flag state after sequence: " + calls);
    }
}
