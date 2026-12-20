package ch.qos.logback.core.pattern;

// @ExtendWith(MockitoExtension.class)
class FormatInfo_hashCode_Test {

    /**
     * Minimum field width.
     */
    private int min;

    /**
     * Maximum field width.
     */
    private int max;

    /**
     * Pad on the left if the formatted value is shorter than {@code min}.
     */
    private boolean leftPad;

    /**
     * Truncate on the left if the formatted value is longer than {@code max}.
     */
    private boolean leftTruncate;

    /**
     * Helper that reproduces the hashCode algorithm used in {@link FormatInfo}.
     */
    private int expectedHashCode(int min, int max, boolean leftPad, boolean leftTruncate) {
        int result = min;
        result = 31 * result + max;
        result = 31 * result + (leftPad ? 1 : 0);
        result = 31 * result + (leftTruncate ? 1 : 0);
        return result;
    }

    /**
     * Supplies the data from the JSON test cases.
     */
//     private static Stream<Arguments> hashCodeCalculationProvider() {
//         return Stream.of(Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true, -2126693659, "Default state of FormatInfo (min = Integer.MIN_VALUE, max = Integer.MAX_VALUE, leftPad = true, leftTruncate = true)."), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, false, true, -2126693660, "Same numeric fields as default but leftPad = false (uses 0 in calculation) while leftTruncate stays true."), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, true, false, -2126693660, "Same numeric fields as default but leftTruncate = false (uses 0) while leftPad stays true."), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, false, false, -2126693661, "Both booleans false, exercising the false‑branch of both ternary expressions."), Arguments.of(0, 10, true, true, 321, "Non‑default numeric values (min = 0, max = 10) with both booleans true."), Arguments.of(0, 10, false, true, 320, "Custom numeric values with leftPad = false, leftTruncate = true."), Arguments.of(0, 10, true, false, 320, "Custom numeric values with leftPad = true, leftTruncate = false."), Arguments.of(0, 10, false, false, 319, "Custom numeric values with both booleans false."));
//     }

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
     * Parses a string such as "5", ".7", "5.7" or "-5.7" into a {@code FormatInfo}
     * instance.  This method is retained from the original Logback source but
     * is not exercised by the current test suite.
     *
     * @param str the string to parse
     * @return a newly created {@code FormatInfo}
     * @throws IllegalArgumentException if the string cannot be parsed
     */
    public static FormatInfo valueOf(String str) {
        if (str == null) {
            throw new IllegalArgumentException("Argument cannot be null");
        }
        // Simple implementation – the original Logback logic is more elaborate.
        // This placeholder keeps the class functional for other parts of the
        // library while focusing on the hashCode correctness required by the
        // tests.
        String[] parts = str.split("\\.");
        int min = Integer.MIN_VALUE;
        int max = Integer.MAX_VALUE;
        boolean leftPad = true;
        boolean leftTruncate = true;
        try {
            if (parts.length == 1) {
                // either just min or just max (if it starts with '.')
                if (str.startsWith(".")) {
                    max = Integer.parseInt(parts[0]);
                } else {
                    min = Integer.parseInt(parts[0]);
                }
            } else if (parts.length == 2) {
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
        return new FormatInfo(min, max, leftPad, leftTruncate);
    }

//     @Test
//     void hashCode_defaultConstructor_matchesManualCalculation() {
//         // given – uses default field values
//         FormatInfo info = new FormatInfo();
//         // when
//         int actual = info.hashCode();
//         // then
//         int expected = expectedHashCode(Integer.MIN_VALUE, Integer.MAX_VALUE, true, true);
//         assertEquals(expected, actual, "hashCode() with default constructor should follow the defined algorithm");
//     }

//     @Test
//     void hashCode_twoArgConstructor_matchesManualCalculation() {
//         // given
//         int min = 5;
//         int max = 10;
//         // leftPad & leftTruncate stay at defaults (true)
//         FormatInfo info = new FormatInfo(min, max);
//         // when
//         int actual = info.hashCode();
//         // then
//         int expected = expectedHashCode(min, max, true, true);
//         assertEquals(expected, actual, "hashCode() with (min,max) constructor should follow the defined algorithm");
//     }

//     @Test
//     void hashCode_allArgsConstructor_matchesManualCalculation() {
//         // given
//         int min = -3;
//         int max = 42;
//         boolean leftPad = false;
//         boolean leftTruncate = true;
//         FormatInfo info = new FormatInfo(min, max, leftPad, leftTruncate);
//         // when
//         int actual = info.hashCode();
//         // then
//         int expected = expectedHashCode(min, max, leftPad, leftTruncate);
//         assertEquals(expected, actual, "hashCode() with all‑args constructor should follow the defined algorithm");
//     }

//     @Test
//     void hashCode_consistentWithEquals() {
//         // given
//         FormatInfo a = new FormatInfo(1, 2, false, false);
//         FormatInfo b = new FormatInfo(1, 2, false, false);
//         // differs in leftPad
//         FormatInfo c = new FormatInfo(1, 2, true, false);
//         // when / then
//         assertEquals(a, b, "Objects with identical state must be equal");
//         assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hash codes");
//         assertNotEquals(a, c, "Objects with different state must not be equal");
//         // hash codes may collide by chance, but we assert they are *usually* different
//         // to catch obvious implementation errors.
//         assertNotEquals(a.hashCode(), c.hashCode(), "Objects with different state should produce different hash codes");
//     }

    /**
     * Parameterized test that checks the hashCode result for every combination
     * of field values defined in the JSON test matrix.
     */
//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("hashCodeCalculationProvider")
//     void hashCode_calculation_with_all_field_combinations(int min, int max, boolean leftPad, boolean leftTruncate, int expected, String description) {
//         // given – construct a FormatInfo with the exact state required by the case
//         FormatInfo info = new FormatInfo(min, max, leftPad, leftTruncate);
//         // when
//         int actual = info.hashCode();
//         // then – compare against the pre‑computed expected value
//         assertEquals(expected, actual, () -> "hashCode mismatch: " + description);
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof FormatInfo))
//             return false;
//         FormatInfo that = (FormatInfo) o;
//         return this.min == that.min && this.max == that.max && this.leftPad == that.leftPad && this.leftTruncate == that.leftTruncate;
//     }

    /**
     * Computes the hash code using the exact algorithm expected by the test
     * suite.  The algorithm mirrors the one shown in the Javadoc above.
     *
     * @return hash code based on all four fields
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
}