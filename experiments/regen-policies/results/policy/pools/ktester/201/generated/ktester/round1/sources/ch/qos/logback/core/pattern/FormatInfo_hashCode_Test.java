package ch.qos.logback.core.pattern;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class FormatInfo_hashCode_Test {

    /**
     * minimum field width
     */
    private int min = Integer.MIN_VALUE;

    /**
     * maximum field width
     */
    private int max = Integer.MAX_VALUE;

    /**
     * pad on the left
     */
    private boolean leftPad = true;

    /**
     * truncate on the left
     */
    private boolean leftTruncate = true;

    /**
     * Unit‑tests that verify the {@link FormatInfo#hashCode()} implementation.
     */
    class FormatInfoHashCodeTest {

        /**
         * Helper that reproduces the algorithm used in {@link FormatInfo#hashCode()}.
         */
        private static int expectedHash(int min, int max, boolean leftPad, boolean leftTruncate) {
            int result = min;
            result = 31 * result + max;
            result = 31 * result + (leftPad ? 1 : 0);
            result = 31 * result + (leftTruncate ? 1 : 0);
            return result;
        }

        /**
         * Creates a {@link FormatInfo} instance and mutates it via the public setters.
         */
        private static FormatInfo buildInfo(int min, int max, boolean leftPad, boolean leftTruncate) {
            FormatInfo info = new FormatInfo();
            info.setMin(min);
            info.setMax(max);
            info.setLeftPad(leftPad);
            info.setLeftTruncate(leftTruncate);
            return info;
        }

        /* --------------------------------------------------------------------- *
     *  Parameter providers
     * --------------------------------------------------------------------- */
        static Stream<Arguments> defaultFlagCombinationsProvider() {
            return Stream.of(Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true, -929), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, false, true, -960), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, true, false, -930), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, false, false, -961));
        }

        static Stream<Arguments> customNumericBoundsProvider() {
            return Stream.of(Arguments.of(0, 0, true, true, 32), Arguments.of(5, 10, false, false, 158565), Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, true, true, -29759));
        }

        static Stream<Arguments> mixedFlagSmallSymmetricBoundsProvider() {
            return Stream.of(Arguments.of(-1, 1, true, true, -28798), Arguments.of(-1, 1, false, true, -28829), Arguments.of(-1, 1, true, false, -28799), Arguments.of(-1, 1, false, false, -930));
        }

        static Stream<Arguments> extremeMinValuesProvider() {
            // Expected hash values computed with the same algorithm as FormatInfo.hashCode()
            return Stream.of(Arguments.of(Integer.MIN_VALUE, 0, true, true, -1187413616), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, false, false, 960039000));
        }

        static Stream<Arguments> extremeMaxValuesProvider() {
            return Stream.of(// note: values may overflow int, but we compare as int
            Arguments.of(0, Integer.MAX_VALUE, true, false, 2147482718L), Arguments.of(0, Integer.MAX_VALUE, false, true, 2147482688L), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, false, false, -992));
        }

        /* --------------------------------------------------------------------- *
     *  Tests
     * --------------------------------------------------------------------- */
        @Test
        void hashCode_defaultConstructor_matchesManualComputation() {
            // defaults
            FormatInfo info = new FormatInfo();
            int actual = info.hashCode();
            int expected = expectedHash(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true);
            assertEquals(expected, actual, "hashCode() should follow the documented algorithm for the default constructor");
        }

        @Test
        void hashCode_allArgsConstructor_matchesManualComputation() {
            int min = -10;
            int max = 20;
            boolean leftPad = false;
            boolean leftTruncate = true;
            FormatInfo info = new FormatInfo(min, max, leftPad, leftTruncate);
            int actual = info.hashCode();
            int expected = expectedHash(min, max, leftPad, leftTruncate);
            assertEquals(expected, actual, "hashCode() should correctly incorporate all constructor arguments");
        }

        @Test
        void hashCode_equalObjects_haveSameHashCode() {
            FormatInfo a = new FormatInfo(5, 15, false, false);
            FormatInfo b = new FormatInfo(5, 15, false, false);
            assertEquals(a, b, "Objects with identical state must be equal");
            assertEquals(a.hashCode(), b.hashCode(), "Equal objects must return the same hash code");
        }

        @Test
        void hashCode_differentObjects_mostLikelyDifferentHashCodes() {
            FormatInfo a = new FormatInfo(1, 2, true, true);
            // only leftPad differs
            FormatInfo b = new FormatInfo(1, 2, false, true);
            assertNotEquals(a, b, "Objects with different state should not be equal");
            assertNotEquals(a.hashCode(), b.hashCode(), "Objects that differ in at least one field should usually produce different hash codes");
        }

        @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
        @MethodSource("defaultFlagCombinationsProvider")
        void hashCode_defaultFlagCombinations(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
            FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
            assertEquals(expected, info.hashCode(), "hashCode() did not match the manually pre‑computed value");
        }

        @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
        @MethodSource("customNumericBoundsProvider")
        void hashCode_customNumericBounds(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
            FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
            assertEquals(expected, info.hashCode(), "hashCode() did not match the expected value for custom numeric bounds");
        }

        @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
        @MethodSource("mixedFlagSmallSymmetricBoundsProvider")
        void hashCode_mixedFlagSmallSymmetricBounds(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
            FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
            assertEquals(expected, info.hashCode(), "hashCode() mismatch for mixed flag combination with small symmetric bounds");
        }

        @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
        @MethodSource("extremeMinValuesProvider")
        void hashCode_extremeMinValues(int min, int max, boolean leftPad, boolean leftTruncate, int expected) {
            FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
            assertEquals(expected, info.hashCode(), "hashCode() overflow handling with extreme min values failed");
        }

        @ParameterizedTest(name = "[{index}] min={0}, max={1}, leftPad={2}, leftTruncate={3} → expected={4}")
        @MethodSource("extremeMaxValuesProvider")
        void hashCode_extremeMaxValues(int min, int max, boolean leftPad, boolean leftTruncate, long expectedLong) {
            // The expected values may exceed the int range; we compare the int bits.
            int expected = (int) expectedLong;
            FormatInfo info = buildInfo(min, max, leftPad, leftTruncate);
            assertEquals(expected, info.hashCode(), "hashCode() overflow handling with extreme max values failed");
        }

        @Test
        void hashCode_asymmetricPositiveNegativeBounds() {
            FormatInfo info = buildInfo(12345, -12345, true, false);
            int expected = 11480881;
            assertEquals(expected, info.hashCode(), "hashCode() with asymmetric bounds did not match expected value");
        }

        @Test
        void hashCode_equalsContract_sameState_sameHash() {
            FormatInfo a = buildInfo(7, 12, true, false);
            FormatInfo b = buildInfo(7, 12, true, false);
            assertEquals(a, b, "Objects with identical state must be equal");
            assertEquals(a.hashCode(), b.hashCode(), "Equal objects must return the same hash code");
        }

        @Test
        void hashCode_equalsContract_differentFlag_differentHash() {
            FormatInfo a = buildInfo(7, 12, true, false);
            FormatInfo c = buildInfo(7, 12, true, true);
            assertNotEquals(a, c, "Objects differing in leftTruncate should not be equal");
            // Pre‑condition: hash of a should be -928 (as per the original JSON data)
            assertEquals(-928, a.hashCode(), "Pre‑condition: hash of a should be -928");
            assertNotEquals(-928, c.hashCode(), "Changing leftTruncate must affect the hash code");
        }
    }

    /**
     * Helper that reproduces the algorithm used in {@link FormatInfo#hashCode()}.
     */
    private static int expectedHash(int min, int max, boolean leftPad, boolean leftTruncate) {
        int result = min;
        result = 31 * result + max;
        result = 31 * result + (leftPad ? 1 : 0);
        result = 31 * result + (leftTruncate ? 1 : 0);
        return result;
    }

    /**
     * Creates a {@link FormatInfo} instance and mutates it via the public setters.
     */
    private static FormatInfo buildInfo(int min, int max, boolean leftPad, boolean leftTruncate) {
        FormatInfo info = new FormatInfo();
        info.setMin(min);
        info.setMax(max);
        info.setLeftPad(leftPad);
        info.setLeftTruncate(leftTruncate);
        return info;
    }

    public int getMin() {
        return min;
    }

    public void setMin(int min) {
        this.min = min;
    }

    public int getMax() {
        return max;
    }

    public void setMax(int max) {
        this.max = max;
    }

    public boolean isLeftPad() {
        return leftPad;
    }

    public void setLeftPad(boolean leftPad) {
        this.leftPad = leftPad;
    }

    public boolean isLeftTruncate() {
        return leftTruncate;
    }

    public void setLeftTruncate(boolean leftTruncate) {
        this.leftTruncate = leftTruncate;
    }

    /**
     * Parses a string such as "5", ".7", "5.7" or "-5.7" into a {@link FormatInfo}
     * object.
     *
     * @param str a non‑null string representation
     * @return a newly created {@link FormatInfo}
     * @throws IllegalArgumentException if the string cannot be parsed
     */
    public static FormatInfo valueOf(String str) {
        if (str == null) {
            throw new IllegalArgumentException("Argument cannot be null");
        }
        int min = Integer.MIN_VALUE;
        int max = Integer.MAX_VALUE;
        boolean leftPad = true;
        boolean leftTruncate = true;
        int dotIdx = str.indexOf('.');
        String minPart;
        String maxPart;
        if (dotIdx == -1) {
            minPart = str;
            maxPart = null;
        } else {
            minPart = str.substring(0, dotIdx);
            maxPart = str.substring(dotIdx + 1);
        }
        if (!minPart.isEmpty()) {
            min = Integer.parseInt(minPart);
        }
        if (maxPart != null && !maxPart.isEmpty()) {
            max = Integer.parseInt(maxPart);
        }
        // For the purpose of the tests we keep the defaults for the flags.
        return new FormatInfo(min, max, leftPad, leftTruncate);
    }

    /**
     * Computes the hash code using the algorithm described in the class Javadoc.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        int result = min;
        result = 31 * result + max;
        result = 31 * result + (leftPad ? 1 : 0);
        result = 31 * result + (leftTruncate ? 1 : 0);
        return result;
    }

    @Override
    public String toString() {
        return "FormatInfo{" + "min=" + min + ", max=" + max + ", leftPad=" + leftPad + ", leftTruncate=" + leftTruncate + '}';
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof FormatInfo))
//             return false;
//         FormatInfo that = (FormatInfo) o;
//         return this.min == that.min && this.max == that.max && this.leftPad == that.leftPad && this.leftTruncate == that.leftTruncate;
//     }
}