package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class PatternLayoutBase_isOutputPatternAsHeader_Test {

    /**
     * Minimal concrete implementation of the abstract {@link PatternLayoutBase}
     * for testing purposes. The only abstract method that must be supplied is
     * {@code getDefaultConverterMap()}, which is not needed for the flag‑related
     * tests, so we simply return an empty map.
     */
//     private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No converters are needed for the tests that only verify the boolean flag.
            return Collections.emptyMap();
        }

        // In older Logback versions the abstract method is named
        // getDefaultConverterMap() and is declared public.  We provide a public
        // implementation that returns an empty map.
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    private static Stream<Arguments> repeatedSameValueProvider() {
        return Stream.of(// true → true
        Arguments.of(new boolean[] { true, true }, true), // false → false
        Arguments.of(new boolean[] { false, false }, false));
    }

    private static Stream<Arguments> multipleToggleEndingTrueProvider() {
        return Stream.of(// true → false → true
        Arguments.of(new boolean[] { true, false, true }));
    }

    private static Stream<Arguments> multipleToggleEndingFalseProvider() {
        return Stream.of(// true → false → false
        Arguments.of(new boolean[] { true, false, false }));
    }

    @Test
    void outputPatternAsHeaderIsFalseByDefault() {
        PatternLayoutBase<String> layout = new TestPatternLayoutBase();
        assertFalse(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be false before any explicit configuration");
    }

    @Test
    void setOutputPatternAsHeaderChangesReturnedValue() {
        PatternLayoutBase<String> layout = new TestPatternLayoutBase();
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after being set to true");
        layout.setOutputPatternAsHeader(false);
        assertFalse(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after being set back to false");
    }

    @ParameterizedTest(name = "[{index}] set sequence {0} → expected {1}")
    @MethodSource("repeatedSameValueProvider")
    @DisplayName("Repeated set to same value retains that value")
    void repeatedSetRetainsValue(boolean[] setSequence, boolean expected) {
        PatternLayoutBase<String> layout = new TestPatternLayoutBase();
        for (boolean v : setSequence) {
            layout.setOutputPatternAsHeader(v);
        }
        assertEquals(expected, layout.isOutputPatternAsHeader(), "After repeated sets the flag should retain the last value");
    }

    @ParameterizedTest(name = "[{index}] set sequence {0} → expected true")
    @MethodSource("multipleToggleEndingTrueProvider")
    @DisplayName("Multiple toggles ending with true")
    void multipleTogglesEndingTrue(boolean[] setSequence) {
        PatternLayoutBase<String> layout = new TestPatternLayoutBase();
        for (boolean v : setSequence) {
            layout.setOutputPatternAsHeader(v);
        }
        assertTrue(layout.isOutputPatternAsHeader(), "Final state after toggles should be true");
    }

    @ParameterizedTest(name = "[{index}] set sequence {0} → expected false")
    @MethodSource("multipleToggleEndingFalseProvider")
    @DisplayName("Multiple toggles ending with false")
    void multipleTogglesEndingFalse(boolean[] setSequence) {
        PatternLayoutBase<String> layout = new TestPatternLayoutBase();
        for (boolean v : setSequence) {
            layout.setOutputPatternAsHeader(v);
        }
        assertFalse(layout.isOutputPatternAsHeader(), "Final state after toggles should be false");
    }

    @Test
    @DisplayName("Independent instances maintain separate flags")
    void independentInstancesMaintainSeparateFlags() {
        // Instance A – set to true
        PatternLayoutBase<String> layoutA = new TestPatternLayoutBase();
        layoutA.setOutputPatternAsHeader(true);
        assertTrue(layoutA.isOutputPatternAsHeader(), "Instance A should report true after being set to true");
        // Instance B – never touched, should stay at default false
        PatternLayoutBase<String> layoutB = new TestPatternLayoutBase();
        assertFalse(layoutB.isOutputPatternAsHeader(), "Instance B should retain the default false value");
    }
}