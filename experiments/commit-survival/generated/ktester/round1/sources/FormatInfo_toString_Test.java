package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class FormatInfo_toString_Test {

    /**
     * Simple DTO used by the parameterized test. Wrapper fields are {@link Integer}
     * / {@link Boolean} so that we can distinguish between “not set” (null) and an
     * explicit value.
     */
    private static final class CustomCase {

        final String name;

        final Integer min;

        final Integer max;

        final Boolean leftPad;

        final Boolean leftTruncate;

        final String expected;

        final String description;

        CustomCase(String name, Integer min, Integer max, Boolean leftPad, Boolean leftTruncate, String expected, String description) {
            this.name = name;
            this.min = min;
            this.max = max;
            this.leftPad = leftPad;
            this.leftTruncate = leftTruncate;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Supplies the custom test cases.
     */
    private static Stream<CustomCase> customCases() {
        return Stream.of(new CustomCase("Default state", null, null, null, null, "FormatInfo(-2147483648, 2147483647, true, true)", "Verify toString() on a newly constructed FormatInfo with default field values."), new CustomCase("Custom min/max – case 1", 0, 10, null, null, "FormatInfo(0, 10, true, true)", "After setting min=0 and max=10 (both within normal range) with default flags, toString should reflect the new values."), new CustomCase("Custom min/max – case 2", -5, 5, false, null, "FormatInfo(-5, 5, false, true)", "Set min=-5, max=5 and leftPad=false (leftTruncate remains true). toString must show the updated flag and bounds."));
    }

    @Test
    void toString_defaultConstructor_matchesExpected() {
        // given
        FormatInfo fi = new FormatInfo();
        // when
        String result = fi.toString();
        // then
        String expected = "FormatInfo(" + Integer.MIN_VALUE + ", " + Integer.MAX_VALUE + ", true, true)";
        assertEquals(expected, result, "toString() should reflect default values set by the no‑arg constructor");
    }

    @Test
    void toString_twoArgConstructor_matchesExpected() {
        // given
        int min = 3;
        int max = 7;
        // leftPad & leftTruncate keep default true
        FormatInfo fi = new FormatInfo(min, max);
        // when
        String result = fi.toString();
        // then
        String expected = "FormatInfo(" + min + ", " + max + ", true, true)";
        assertEquals(expected, result, "toString() should include default leftPad/leftTruncate values when only min/max are supplied");
    }

    @Test
    void toString_fullConstructor_matchesExpected() {
        // given
        int min = 5;
        int max = 10;
        boolean leftPad = false;
        boolean leftTruncate = false;
        FormatInfo fi = new FormatInfo(min, max, leftPad, leftTruncate);
        // when
        String result = fi.toString();
        // then
        String expected = "FormatInfo(" + min + ", " + max + ", " + leftPad + ", " + leftTruncate + ")";
        assertEquals(expected, result, "toString() should reflect all fields supplied via the full constructor");
    }

    /**
     * Parameterized test that covers the custom‑state scenarios described in the
     * JSON test case document. Each {@link CustomCase} instance contains the
     * configuration to apply to a freshly created {@link FormatInfo} and the
     * expected {@code toString()} result.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("customCases")
    void toString_customScenarios(CustomCase tc) {
        // given – a fresh instance with default values
        FormatInfo fi = new FormatInfo();
        // apply the modifications described in the test case
        if (tc.min != null) {
            fi.setMin(tc.min);
        }
        if (tc.max != null) {
            fi.setMax(tc.max);
        }
        if (tc.leftPad != null) {
            fi.setLeftPad(tc.leftPad);
        }
        if (tc.leftTruncate != null) {
            fi.setLeftTruncate(tc.leftTruncate);
        }
        // when
        String result = fi.toString();
        // then
        assertEquals(tc.expected, result, tc.description);
    }
}
