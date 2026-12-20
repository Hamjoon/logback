package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class FormatInfo_setMax_Test {

    /**
     * Instance under test, recreated before each test method.
     */
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor so that the default values are applied.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        formatInfo = null;
    }

    /**
     * Provides the test data for the "various integer values" group.
     */
    private static Stream<Arguments> provideVariousIntegerValues() {
        return Stream.of(// Typical positive integer
        Arguments.of(10, "After calling setMax(10), getMax() returns 10", "Verify that a typical positive integer is stored correctly"), // Zero
        Arguments.of(0, "After calling setMax(0), getMax() returns 0", "Verify that zero is accepted and stored correctly"), // Negative integer
        Arguments.of(-5, "After calling setMax(-5), getMax() returns -5", "Verify that a negative integer is accepted and stored correctly"), // Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE, "After calling setMax(Integer.MAX_VALUE), getMax() returns Integer.MAX_VALUE", "Verify that the maximum possible int value is stored without overflow"), // Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE, "After calling setMax(Integer.MIN_VALUE), getMax() returns Integer.MIN_VALUE", "Verify that the minimum possible int value is stored without underflow"));
    }

    /**
     * Provides the test data for the "adjacent boundary values" group.
     */
    private static Stream<Arguments> provideAdjacentBoundaryValues() {
        return Stream.of(// One below Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE - 1, "After calling setMax(2147483646), getMax() returns 2147483646", "Verify that a value just below Integer.MAX_VALUE is stored correctly."), // One above Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE + 1, "After calling setMax(-2147483647), getMax() returns -2147483647", "Verify that a value just above Integer.MIN_VALUE is stored correctly."));
    }

    @Test
    @DisplayName("setMax should update the max value")
    void setMax_updatesMax() {
        // given
        int newMax = 123;
        // when
        formatInfo.setMax(newMax);
        // then
        assertEquals(newMax, formatInfo.getMax(), "The max value should be updated to the value passed to setMax()");
    }

    @Test
    @DisplayName("setMax should not affect the min value")
    void setMax_doesNotChangeMin() {
        // given
        // default is 0 (as per source, not shown here)
        int originalMin = formatInfo.getMin();
        int newMax = 50;
        // when
        formatInfo.setMax(newMax);
        // then
        assertEquals(originalMin, formatInfo.getMin(), "The min value should remain unchanged after calling setMax()");
    }

    @Test
    @DisplayName("setMax should not affect left‑pad and left‑truncate flags")
    void setMax_doesNotChangePaddingOrTruncationFlags() {
        // given
        boolean originalLeftPad = formatInfo.isLeftPad();
        boolean originalLeftTruncate = formatInfo.isLeftTruncate();
        int newMax = 200;
        // when
        formatInfo.setMax(newMax);
        // then
        assertEquals(originalLeftPad, formatInfo.isLeftPad(), "Left‑pad flag should remain unchanged after setMax()");
        assertEquals(originalLeftTruncate, formatInfo.isLeftTruncate(), "Left‑truncate flag should remain unchanged after setMax()");
    }

    @Test
    @DisplayName("setMax with Integer.MAX_VALUE should keep the default max")
    void setMax_withMaxIntValue() {
        // given
        int maxInt = Integer.MAX_VALUE;
        // when
        formatInfo.setMax(maxInt);
        // then
        assertEquals(maxInt, formatInfo.getMax(), "Setting max to Integer.MAX_VALUE should be reflected by getMax()");
    }

    @Test
    @DisplayName("setMax with a negative value should store the negative value")
    void setMax_withNegativeValue() {
        // given
        int negativeMax = -5;
        // when
        formatInfo.setMax(negativeMax);
        // then
        assertEquals(negativeMax, formatInfo.getMax(), "Negative values should be stored as‑is; no validation is performed in setMax()");
    }

    /**
     * Test a range of typical, boundary and extreme integer values.
     *
     * <p>The data originates from the JSON test case group
     * <em>"setMax - various integer values"</em>.</p>
     */
    @ParameterizedTest(name = "{index} => max={0} : {2}")
    @MethodSource("provideVariousIntegerValues")
    @DisplayName("setMax - various integer values")
    void setMax_variousIntegerValues(int max, String expectedMessage, String description) {
        // when
        formatInfo.setMax(max);
        // then
        assertEquals(max, formatInfo.getMax(), () -> "Expected getMax() to return " + max + ". " + description);
    }

    /**
     * Test values that sit just inside the int limits.
     *
     * <p>The data originates from the JSON test case group
     * <em>"setMax - adjacent boundary values"</em>.</p>
     */
    @ParameterizedTest(name = "{index} => max={0} : {2}")
    @MethodSource("provideAdjacentBoundaryValues")
    @DisplayName("setMax - adjacent boundary values")
    void setMax_adjacentBoundaryValues(int max, String expectedMessage, String description) {
        // when
        formatInfo.setMax(max);
        // then
        assertEquals(max, formatInfo.getMax(), () -> "Expected getMax() to return " + max + ". " + description);
    }
}
