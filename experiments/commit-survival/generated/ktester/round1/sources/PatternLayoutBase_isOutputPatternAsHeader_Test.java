package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_isOutputPatternAsHeader_Test {

    private TestPatternLayout layout;

    /**
     * Concrete implementation of the abstract class used for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // For the purpose of these tests an empty map is sufficient.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // The actual layout content is irrelevant for these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC and guarantees no leftover state.
        layout = null;
    }

    /**
     * Supplies the test data for {@link #outputPatternAsHeaderSequence(boolean[], boolean)}.
     *
     * The data mirrors the JSON cases:
     *   1. Set true then false → expected false.
     *   2. Set true twice          → expected true.
     */
    private static Stream<Arguments> outputPatternAsHeaderSequences() {
        return Stream.of(// Case: set true then false → false
        Arguments.of(new boolean[] { true, false }, false), // Case: set true twice → true
        Arguments.of(new boolean[] { true, true }, true));
    }

    @Test
    void defaultOutputPatternAsHeaderIsFalse() {
        // GIVEN a newly constructed PatternLayoutBase (via TestPatternLayout)
        // WHEN we query the flag
        boolean result = layout.isOutputPatternAsHeader();
        // THEN it should be false by default
        assertFalse(result, "outputPatternAsHeader should be false by default");
    }

    @Test
    void setOutputPatternAsHeaderTrueReflectsInIsOutputPatternAsHeader() {
        // GIVEN a layout with the flag set to true
        layout.setOutputPatternAsHeader(true);
        // WHEN we query the flag
        boolean result = layout.isOutputPatternAsHeader();
        // THEN it should return true
        assertTrue(result, "outputPatternAsHeader should be true after being set to true");
    }

    @Test
    void setOutputPatternAsHeaderFalseReflectsInIsOutputPatternAsHeader() {
        // GIVEN a layout where we explicitly set the flag to false
        layout.setOutputPatternAsHeader(false);
        // WHEN we query the flag
        boolean result = layout.isOutputPatternAsHeader();
        // THEN it should return false
        assertFalse(result, "outputPatternAsHeader should be false after being set to false");
    }

    /**
     * Parameterized test that covers the remaining scenarios from the JSON test definition:
     * <ul>
     *   <li>Setting the flag to true then false.</li>
     *   <li>Calling setOutputPatternAsHeader(true) twice.</li>
     * </ul>
     *
     * Each argument consists of:
     *   - an array of boolean values to be applied sequentially via {@code setOutputPatternAsHeader}
     *   - the expected boolean result after the last call
     */
    @ParameterizedTest(name = "[{index}] setSequence={0} => expected={1}")
    @MethodSource("outputPatternAsHeaderSequences")
    void outputPatternAsHeaderSequence(boolean[] setSequence, boolean expected) {
        // Apply each value in the sequence to the layout.
        for (boolean value : setSequence) {
            layout.setOutputPatternAsHeader(value);
        }
        // Verify that the getter reflects the final state.
        assertEquals(expected, layout.isOutputPatternAsHeader(), () -> "After applying sequence " + java.util.Arrays.toString(setSequence) + ", isOutputPatternAsHeader() should be " + expected);
    }
}
