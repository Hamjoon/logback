package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FormatInfo_hashCode_Test {

    /**
     * Helper that reproduces the hashCode algorithm used in {@link FormatInfo}.
     */
    private int expectedHashCode(int min, int max, boolean leftPad, boolean leftTruncate) {
        int result = min;
        result = (31 * result) + max;
        result = (31 * result) + (leftPad ? 1 : 0);
        result = (31 * result) + (leftTruncate ? 1 : 0);
        return result;
    }

    /**
     * Supplies the data from the JSON test cases.
     */
    private static Stream<Arguments> hashCodeCalculationProvider() {
        return Stream.of(// Default state (both booleans true)
        Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true, -2126693659, "Default state of FormatInfo (min = Integer.MIN_VALUE, max = Integer.MAX_VALUE, leftPad = true, leftTruncate = true)."), // leftPad false, leftTruncate true
        Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, false, true, -2126693660, "Same numeric fields as default but leftPad = false (uses 0 in calculation) while leftTruncate stays true."), // leftPad true, leftTruncate false
        Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, true, false, -2126693660, "Same numeric fields as default but leftTruncate = false (uses 0) while leftPad stays true."), // both booleans false
        Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, false, false, -2126693661, "Both booleans false, exercising the false‑branch of both ternary expressions."), // Custom numeric values, both booleans true
        Arguments.of(0, 10, true, true, 321, "Non‑default numeric values (min = 0, max = 10) with both booleans true."), // Custom numeric values, leftPad false, leftTruncate true
        Arguments.of(0, 10, false, true, 320, "Custom numeric values with leftPad = false, leftTruncate = true."), // Custom numeric values, leftPad true, leftTruncate false
        Arguments.of(0, 10, true, false, 320, "Custom numeric values with leftPad = true, leftTruncate = false."), // Custom numeric values, both booleans false
        Arguments.of(0, 10, false, false, 319, "Custom numeric values with both booleans false."));
    }

    @Test
    void hashCode_defaultConstructor_matchesManualCalculation() {
        // given
        // uses default field values
        FormatInfo info = new FormatInfo();
        // when
        int actual = info.hashCode();
        // then
        int expected = expectedHashCode(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true);
        assertEquals(expected, actual, "hashCode() with default constructor should follow the defined algorithm");
    }

    @Test
    void hashCode_twoArgConstructor_matchesManualCalculation() {
        // given
        int min = 5;
        int max = 10;
        // leftPad & leftTruncate stay at defaults (true)
        FormatInfo info = new FormatInfo(min, max);
        // when
        int actual = info.hashCode();
        // then
        int expected = expectedHashCode(min, max, true, true);
        assertEquals(expected, actual, "hashCode() with (min,max) constructor should follow the defined algorithm");
    }

    @Test
    void hashCode_allArgsConstructor_matchesManualCalculation() {
        // given
        int min = -3;
        int max = 42;
        boolean leftPad = false;
        boolean leftTruncate = true;
        FormatInfo info = new FormatInfo(min, max, leftPad, leftTruncate);
        // when
        int actual = info.hashCode();
        // then
        int expected = expectedHashCode(min, max, leftPad, leftTruncate);
        assertEquals(expected, actual, "hashCode() with all‑args constructor should follow the defined algorithm");
    }

    @Test
    void hashCode_consistentWithEquals() {
        // given
        FormatInfo a = new FormatInfo(1, 2, false, false);
        FormatInfo b = new FormatInfo(1, 2, false, false);
        // differs in leftPad
        FormatInfo c = new FormatInfo(1, 2, true, false);
        // when / then
        assertEquals(a, b, "Objects with identical state must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hash codes");
        assertNotEquals(a, c, "Objects with different state must not be equal");
        // hash codes may collide by chance, but we assert they are *usually* different
        // to catch obvious implementation errors.
        assertNotEquals(a.hashCode(), c.hashCode(), "Objects with different state should produce different hash codes");
    }

    /**
     * Parameterized test that checks the hashCode result for every combination
     * of field values defined in the JSON test matrix.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("hashCodeCalculationProvider")
    void hashCode_calculation_with_all_field_combinations(int min, int max, boolean leftPad, boolean leftTruncate, int expected, String description) {
        // given – construct a FormatInfo with the exact state required by the case
        FormatInfo info = new FormatInfo(min, max, leftPad, leftTruncate);
        // when
        int actual = info.hashCode();
        // then – compare against the pre‑computed expected value
        assertEquals(expected, actual, () -> "hashCode mismatch: " + description);
    }
}
