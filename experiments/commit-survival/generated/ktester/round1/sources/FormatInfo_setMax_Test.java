package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FormatInfo_setMax_Test {

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no leftover reference is kept.
        formatInfo = null;
    }

    /**
     * Supplies typical and edge case values for the {@code setMax} method.
     *
     * <p>Each {@link Arguments} contains:
     * <ul>
     *   <li>the value to pass to {@code setMax}</li>
     *   <li>a description used as the test's display name</li>
     * </ul>
     */
    private static Stream<Arguments> maxValuesProvider() {
        return Stream.of(// --- group: setMax functionality ---
        Arguments.of(10, "Set a typical positive max value and verify it is stored correctly."), Arguments.of(0, "Set max to zero; the method should accept zero and the getter should return zero."), Arguments.of(-5, "Set a negative max value; although unusual, the setter stores the value unchanged."), Arguments.of(Integer.MAX_VALUE, "Set max to Integer.MAX_VALUE (the default). The getter should return the same maximum integer."), Arguments.of(Integer.MIN_VALUE, "Set max to Integer.MIN_VALUE to ensure the setter handles the full int range."), // --- group: setMax edge values ---
        Arguments.of(Integer.MAX_VALUE - 1, "Set max to Integer.MAX_VALUE-1 to verify handling of large positive values just below the maximum."), Arguments.of(Integer.MIN_VALUE + 1, "Set max to Integer.MIN_VALUE+1 to verify handling of large negative values just above the minimum."));
    }

    @Test
    @DisplayName("setMax should update the max field from default Integer.MAX_VALUE")
    void setMax_updatesMaxValue() {
        // given
        int newMax = 42;
        // when
        formatInfo.setMax(newMax);
        // then
        assertEquals(newMax, formatInfo.getMax(), "The max value should be updated to the value passed to setMax()");
    }

    @Test
    @DisplayName("setMax should override a previously set max value")
    void setMax_overwritesPreviousValue() {
        // given
        int firstMax = 10;
        int secondMax = 99;
        formatInfo.setMax(firstMax);
        assertEquals(firstMax, formatInfo.getMax(), "Pre‑condition: max should be firstMax after first call");
        // when
        formatInfo.setMax(secondMax);
        // then
        assertEquals(secondMax, formatInfo.getMax(), "The max value should be overwritten by the second call to setMax()");
    }

    @Test
    @DisplayName("setMax should not affect other properties (min, leftPad, leftTruncate)")
    void setMax_doesNotAffectOtherProperties() {
        // given
        int min = 5;
        formatInfo.setMin(min);
        formatInfo.setLeftPad(true);
        formatInfo.setLeftTruncate(true);
        int originalMin = formatInfo.getMin();
        boolean originalLeftPad = formatInfo.isLeftPad();
        boolean originalLeftTruncate = formatInfo.isLeftTruncate();
        // when
        formatInfo.setMax(123);
        // then
        assertEquals(originalMin, formatInfo.getMin(), "min should remain unchanged");
        assertEquals(originalLeftPad, formatInfo.isLeftPad(), "leftPad flag should remain unchanged");
        assertEquals(originalLeftTruncate, formatInfo.isLeftTruncate(), "leftTruncate flag should remain unchanged");
    }

    @Test
    @DisplayName("setMax should accept negative values")
    void setMax_acceptsNegativeValue() {
        // given
        int negativeMax = -7;
        // when
        formatInfo.setMax(negativeMax);
        // then
        assertEquals(negativeMax, formatInfo.getMax(), "setMax should allow negative values (no validation in implementation)");
    }

    @ParameterizedTest(name = "[{index}] max = {0} → {1}")
    @MethodSource("maxValuesProvider")
    @DisplayName("setMax should correctly store a wide range of integer values")
    void setMax_parameterised(int maxValue, String description) {
        // given – the description is only for readability in the test report
        // when
        formatInfo.setMax(maxValue);
        // then
        assertEquals(maxValue, formatInfo.getMax(), () -> "Failed for case: " + description);
    }
}