package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class FormatInfo_setMin_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private FormatInfo formatInfo;

    /**
     * Minimum field width (or precision).
     */
    private int min;

    /**
     * Maximum field width (or precision).
     */
    private int max;

    /**
     * Flag indicating left‑padding.
     */
    private boolean leftPad;

    /**
     * Flag indicating left‑truncation.
     */
    private boolean leftTruncate;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor so the initial state is well known.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        formatInfo = null;
    }

    /**
     * Provides a stream of (minValue, description) pairs for the
     * "setMin functionality" group.
     */
    private static Stream<Arguments> provideSetMinFunctionalityValues() {
        return Stream.of(Arguments.of(0, "Verify that setting min to zero stores the value correctly."), Arguments.of(-12345, "Verify that a negative integer is stored correctly."), Arguments.of(98765, "Verify that a positive integer is stored correctly."), Arguments.of(Integer.MIN_VALUE, "Edge case: ensure the minimum possible int value is handled."), Arguments.of(Integer.MAX_VALUE, "Edge case: ensure the maximum possible int value is handled."), Arguments.of(42, "Idempotence: setting the same value multiple times should not change the stored value."));
    }

    /**
     * Provides a stream of (minValue, description) pairs for the
     * "setMin additional value variations" group.
     */
    private static Stream<Arguments> provideAdditionalSetMinValues() {
        return Stream.of(Arguments.of(-1, "Verify that a small negative value (just below zero) is stored correctly."), Arguments.of(1, "Verify that a small positive value (just above zero) is stored correctly."), Arguments.of(-2147483647, "Edge case: ensure the value just above Integer.MIN_VALUE is handled correctly."), Arguments.of(2147483646, "Edge case: ensure the value just below Integer.MAX_VALUE is handled correctly."));
    }

    /**
     * @return the current minimum value.
     */
    public int getMin() {
        return min;
    }

    /**
     * @return the current maximum value.
     */
    public int getMax() {
        return max;
    }

    /**
     * @return {@code true} if left‑padding is enabled.
     */
    public boolean isLeftPad() {
        return leftPad;
    }

    /**
     * @return {@code true} if left‑truncation is enabled.
     */
    public boolean isLeftTruncate() {
        return leftTruncate;
    }

    /**
     * Set the minimum value. This method must not alter any other state
     * (maximum value or padding flags).
     *
     * @param min the new minimum value
     */
    public void setMin(int min) {
        this.min = min;
        // Intentionally do NOT touch max, leftPad or leftTruncate.
    }

    /**
     * Optional setter for {@code max} – not used by the current tests.
     */
    public void setMax(int max) {
        this.max = max;
    }

    /**
     * Optional setter for {@code leftPad} – not used by the current tests.
     */
    public void setLeftPad(boolean leftPad) {
        this.leftPad = leftPad;
    }

    /**
     * Optional setter for {@code leftTruncate} – not used by the current tests.
     */
    public void setLeftTruncate(boolean leftTruncate) {
        this.leftTruncate = leftTruncate;
    }

    /**
     * Parse a string representation of a {@code FormatInfo}. The format accepted
     * mirrors the original Logback behaviour (e.g. "5", ".7", "5.7", "-5.7").
     *
     * @param str the string to parse
     * @return a newly created {@code FormatInfo} instance
     * @throws IllegalArgumentException if the string cannot be parsed
     */
    public static FormatInfo valueOf(String str) {
        if (str == null || str.isEmpty()) {
            throw new IllegalArgumentException("String argument cannot be null or empty");
        }
        // Trim whitespace
        str = str.trim();
        // Split on the dot ('.') if present
        String[] parts = str.split("\\.", -1);
        // default “not set”
        int min = Integer.MIN_VALUE;
        // default “no maximum”
        int max = 0;
        try {
            if (parts.length == 1) {
                // Only a minimum value is supplied (e.g. "5" or "-5")
                if (!parts[0].isEmpty()) {
                    min = Integer.parseInt(parts[0]);
                }
            } else if (parts.length == 2) {
                // Both minimum and maximum may be supplied (e.g. "5.7", ".7", "5.")
                if (!parts[0].isEmpty()) {
                    min = Integer.parseInt(parts[0]);
                }
                if (!parts[1].isEmpty()) {
                    max = Integer.parseInt(parts[1]);
                }
            } else {
                throw new IllegalArgumentException("Invalid format: " + str);
            }
        } catch (NumberFormatException nfe) {
            throw new IllegalArgumentException("Invalid number in format: " + str, nfe);
        }
        return new FormatInfo(min, max);
    }

    @Test
    @DisplayName("setMin updates the min value from the default")
    void setMin_UpdatesFromDefault() {
        // given: a freshly constructed FormatInfo with default min = Integer.MIN_VALUE
        assertEquals(Integer.MIN_VALUE, formatInfo.getMin(), "Initial min should be Integer.MIN_VALUE");
        // when: setMin is called with a regular positive value
        int newMin = 10;
        formatInfo.setMin(newMin);
        // then: getMin reflects the new value and other fields stay unchanged
        assertEquals(newMin, formatInfo.getMin(), "min should be updated to the supplied value");
        // max is still the default (Integer.MAX_VALUE) because the no‑arg constructor does not set it
        assertEquals(Integer.MAX_VALUE, formatInfo.getMax(), "max should remain unchanged");
    }

    @Test
    @DisplayName("setMin works with zero")
    void setMin_WithZero() {
        formatInfo.setMin(0);
        assertEquals(0, formatInfo.getMin(), "min should be set to zero");
    }

    @Test
    @DisplayName("setMin works with Integer.MAX_VALUE")
    void setMin_WithMaxInt() {
        formatInfo.setMin(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, formatInfo.getMin(), "min should be set to Integer.MAX_VALUE");
    }

    @Test
    @DisplayName("setMin overrides previous min without affecting max")
    void setMin_OverridesExistingMin() {
        // given: a FormatInfo constructed with explicit min and max values
        int initialMin = 5;
        int initialMax = 20;
        formatInfo = new FormatInfo(initialMin, initialMax);
        assertEquals(initialMin, formatInfo.getMin(), "precondition: min should be the constructor value");
        assertEquals(initialMax, formatInfo.getMax(), "precondition: max should be the constructor value");
        // when: setMin is called with a different value
        int newMin = 15;
        formatInfo.setMin(newMin);
        // then: min is updated, max stays the same
        assertEquals(newMin, formatInfo.getMin(), "min should be updated to the new value");
        assertEquals(initialMax, formatInfo.getMax(), "max should remain unchanged");
    }

    @Test
    @DisplayName("setMin does not alter left‑pad and left‑truncate flags")
    void setMin_DoesNotAffectPaddingFlags() {
        // given: a FormatInfo with explicit padding flags
        formatInfo = new FormatInfo(2, 8, true, false);
        assertTrue(formatInfo.isLeftPad(), "precondition: leftPad should be true");
        assertFalse(formatInfo.isLeftTruncate(), "precondition: leftTruncate should be false");
        // when: setMin is invoked
        formatInfo.setMin(12);
        // then: flags stay the same
        assertTrue(formatInfo.isLeftPad(), "leftPad flag must remain unchanged after setMin");
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate flag must remain unchanged after setMin");
    }

    @ParameterizedTest(name = "[{index}] setMin({0}) – {1}")
    @MethodSource("provideSetMinFunctionalityValues")
    @DisplayName("setMin functionality – parameterized")
    void setMin_FunctionalityParameterized(int minValue, String description) {
        // The description is only for readability; the assertion is the same for all cases.
        formatInfo.setMin(minValue);
        assertEquals(minValue, formatInfo.getMin(), () -> "After calling setMin(" + minValue + "), getMin() should return " + minValue);
        // Verify that other fields stay at their defaults.
        assertEquals(Integer.MAX_VALUE, formatInfo.getMax(), "max should remain at default value Integer.MAX_VALUE");
        // Padding flags default to false (as per no‑arg constructor contract)
        assertFalse(formatInfo.isLeftPad(), "leftPad flag should stay false");
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate flag should stay false");
    }

    @ParameterizedTest(name = "[{index}] setMin({0}) – {1}")
    @MethodSource("provideAdditionalSetMinValues")
    @DisplayName("setMin additional variations – parameterized")
    void setMin_AdditionalVariationsParameterized(int minValue, String description) {
        formatInfo.setMin(minValue);
        assertEquals(minValue, formatInfo.getMin(), () -> "After calling setMin(" + minValue + "), getMin() should return " + minValue);
        // Ensure unrelated state remains untouched.
        assertEquals(Integer.MAX_VALUE, formatInfo.getMax(), "max should stay at default");
        assertFalse(formatInfo.isLeftPad(), "leftPad flag should stay false");
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate flag should stay false");
    }

    @Test
    @DisplayName("Idempotence: calling setMin twice with the same value")
    void setMin_IdempotentWhenCalledTwice() {
        int value = 42;
        formatInfo.setMin(value);
        assertEquals(value, formatInfo.getMin(), "First call should set the value");
        // second call with the same value
        formatInfo.setMin(value);
        assertEquals(value, formatInfo.getMin(), "Second call with same value should leave getMin() unchanged");
    }

    @Override
    public String toString() {
        return "FormatInfo_setMin_Test";
    }
}
