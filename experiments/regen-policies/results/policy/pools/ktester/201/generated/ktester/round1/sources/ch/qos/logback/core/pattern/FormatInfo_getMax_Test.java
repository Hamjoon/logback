package ch.qos.logback.core.pattern;

// @ExtendWith(MockitoExtension.class)
class FormatInfo_getMax_Test {

    private FormatInfo formatInfo;

    /**
     * Minimum field width (not used by the current tests).
     */
    private int min = 0;

    /**
     * Maximum field width.
     */
    private int max = Integer.MAX_VALUE;

    /**
     * Left‑pad flag (not used by the current tests).
     */
    private boolean leftPad = false;

    /**
     * Left‑truncate flag (not used by the current tests).
     */
    private boolean leftTruncate = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance using the no‑arg constructor for each test.
        formatInfo = new FormatInfo();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this class; method kept for symmetry.
        formatInfo = null;
    }

    /**
     * Returns the current maximum width.
     */
    public int getMax() {
        return max;
    }

    /**
     * Sets a new maximum width.
     */
    public void setMax(int max) {
        this.max = max;
    }

    /**
     * Returns the current minimum width.
     */
    public int getMin() {
        return min;
    }

    /**
     * Sets a new minimum width.
     */
    public void setMin(int min) {
        this.min = min;
    }

    /**
     * Returns whether left‑padding is enabled.
     */
    public boolean isLeftPad() {
        return leftPad;
    }

    /**
     * Enables / disables left‑padding.
     */
    public void setLeftPad(boolean leftPad) {
        this.leftPad = leftPad;
    }

    /**
     * Returns whether left‑truncation is enabled.
     */
    public boolean isLeftTruncate() {
        return leftTruncate;
    }

    /**
     * Enables / disables left‑truncation.
     */
    public void setLeftTruncate(boolean leftTruncate) {
        this.leftTruncate = leftTruncate;
    }

    /**
     * Parse a format string such as {@code "%5.3"}, {@code "%5"} or {@code "%.7"}
     * into a {@link FormatInfo} instance.
     *
     * @param str a non‑null format string (the leading {@code '%'} is optional)
     * @return a newly created {@code FormatInfo}
     * @throws IllegalArgumentException if the string cannot be parsed
     */
    public static FormatInfo valueOf(String str) {
        if (str == null) {
            throw new IllegalArgumentException("format string cannot be null");
        }
        String s = str.trim();
        // Strip a leading '%' if present – the tests use strings that start with '%'.
        if (s.startsWith("%")) {
            s = s.substring(1);
        }
        int min = 0;
        int max = Integer.MAX_VALUE;
        // The format can be:
        //   max          (e.g. "5")
        //   min          (e.g. ".7")
        //   max.min      (e.g. "5.7")
        //   max.         (e.g. "5.")
        //   .min         (e.g. ".7")
        // Empty parts are ignored.
        if (s.isEmpty()) {
            // nothing to parse – keep defaults
            return new FormatInfo(min, max);
        }
        // keep trailing empty strings
        String[] parts = s.split("\\.", -1);
        if (parts.length == 1) {
            // No dot – the whole string is the max value
            max = Integer.parseInt(parts[0]);
        } else {
            // At least one dot – left side is max (if present), right side is min (if present)
            if (!parts[0].isEmpty()) {
                max = Integer.parseInt(parts[0]);
            }
            if (parts.length > 1 && !parts[1].isEmpty()) {
                min = Integer.parseInt(parts[1]);
            }
        }
        return new FormatInfo(min, max);
    }

//     @Test
//     @DisplayName("Default constructor should set max to Integer.MAX_VALUE")
//     void defaultConstructorReturnsMaxInteger() {
//         int actualMax = formatInfo.getMax();
//         assertEquals(Integer.MAX_VALUE, actualMax, "When a FormatInfo is created with the default constructor, max must be Integer.MAX_VALUE");
//     }

//     @Test
//     @DisplayName("Constructor with explicit max should return that value")
//     void constructorWithExplicitMaxReturnsProvidedValue() {
//         int expectedMax = 42;
//         FormatInfo customInfo = new FormatInfo(5, expectedMax);
//         int actualMax = customInfo.getMax();
//         assertEquals(expectedMax, actualMax, "The max supplied to the (int min, int max) constructor must be returned by getMax()");
//     }

//     @Test
//     @DisplayName("setMax should update the max value returned by getMax")
//     void setMaxUpdatesMaxValue() {
//         int newMax = 7;
//         formatInfo.setMax(newMax);
//         assertEquals(newMax, formatInfo.getMax(), "After calling setMax, getMax must return the newly set value");
//     }

//     @Test
//     @DisplayName("setMax with Integer.MAX_VALUE restores default behaviour")
//     void setMaxToIntegerMaxRestoresDefault() {
//         formatInfo.setMax(Integer.MAX_VALUE);
//         int actualMax = formatInfo.getMax();
//         assertEquals(Integer.MAX_VALUE, actualMax, "Setting max to Integer.MAX_VALUE should make getMax return Integer.MAX_VALUE");
//     }

//     @Test
//     @DisplayName("Set max to a positive value")
//     void setMaxPositiveValue() {
//         int maxValue = 123;
//         formatInfo.setMax(maxValue);
//         assertEquals(maxValue, formatInfo.getMax(), "After calling setMax(123) on a FormatInfo instance, getMax() must return 123.");
//     }

//     @Test
//     @DisplayName("Set max to zero")
//     void setMaxZero() {
//         int maxValue = 0;
//         formatInfo.setMax(maxValue);
//         assertEquals(maxValue, formatInfo.getMax(), "Setting max to zero via setMax(0) should be reflected by getMax() returning 0.");
//     }

//     @Test
//     @DisplayName("Set max to a negative value")
//     void setMaxNegativeValue() {
//         int maxValue = -42;
//         formatInfo.setMax(maxValue);
//         assertEquals(maxValue, formatInfo.getMax(), "Even if a negative value is supplied to setMax(-42), getMax() should return the stored negative value.");
//     }

//     @Test
//     @DisplayName("Multiple successive setMax calls")
//     void multipleSuccessiveSetMaxCalls() {
//         formatInfo.setMax(10);
//         formatInfo.setMax(9999);
//         assertEquals(9999, formatInfo.getMax(), "Calling setMax(10) followed by setMax(9999) should result in getMax() returning 9999.");
//     }

//     @Test
//     @DisplayName("Integration with valueOf parsing (max only)")
//     void valueOfParsesMaxOnly() {
//         String formatString = "%5.3";
//         FormatInfo parsed = FormatInfo.valueOf(formatString);
//         assertEquals(5, parsed.getMax(), "When FormatInfo.valueOf(\"%5.3\") parses the format string, getMax() must return 5.");
//     }

//     @Test
//     @DisplayName("Explicit max to Integer.MAX_VALUE via setMax")
//     void explicitMaxIntegerMax() {
//         int maxValue = Integer.MAX_VALUE;
//         formatInfo.setMax(maxValue);
//         assertEquals(maxValue, formatInfo.getMax(), "Calling setMax(Integer.MAX_VALUE) should store the maximum possible int value.");
//     }

//     @Test
//     @DisplayName("Explicit max to Integer.MIN_VALUE via setMax")
//     void explicitMaxIntegerMin() {
//         int maxValue = Integer.MIN_VALUE;
//         formatInfo.setMax(maxValue);
//         assertEquals(maxValue, formatInfo.getMax(), "Calling setMax(Integer.MIN_VALUE) should store the smallest possible int value.");
//     }

//     @Test
//     @DisplayName("Set max after setting min")
//     void setMaxAfterSettingMin() {
//         formatInfo.setMin(3);
//         formatInfo.setMax(8);
//         assertEquals(8, formatInfo.getMax(), "After setMin(3) and then setMax(8), getMax() should return 8, confirming that min does not affect max.");
//     }

//     @Test
//     @DisplayName("Set max after enabling left padding")
//     void setMaxAfterLeftPad() {
//         formatInfo.setLeftPad(true);
//         formatInfo.setMax(12);
//         assertEquals(12, formatInfo.getMax(), "Calling setLeftPad(true) followed by setMax(12) must still result in getMax() returning 12.");
//     }

//     @Test
//     @DisplayName("Set max after enabling left truncation")
//     void setMaxAfterLeftTruncate() {
//         formatInfo.setLeftTruncate(true);
//         formatInfo.setMax(7);
//         assertEquals(7, formatInfo.getMax(), "Calling setLeftTruncate(true) and then setMax(7) should leave max unchanged at 7.");
//     }

//     @Test
//     @DisplayName("Repeated setMax with same value")
//     void repeatedSetMaxSameValue() {
//         formatInfo.setMax(15);
//         formatInfo.setMax(15);
//         assertEquals(15, formatInfo.getMax(), "Calling setMax(15) twice should still result in getMax() returning 15; no side‑effects from repeated identical assignments.");
//     }

//     @Test
//     @DisplayName("Set max to a large non‑boundary value")
//     void setMaxLargeNonBoundaryValue() {
//         int maxValue = 1_000_000;
//         formatInfo.setMax(maxValue);
//         assertEquals(maxValue, formatInfo.getMax(), "Setting max to a large positive number (1,000,000) must be stored correctly.");
//     }

//     @Test
//     @DisplayName("Integration with valueOf parsing containing both max and min")
//     void valueOfParsesMaxAndMin() {
//         String formatString = "%10.5";
//         FormatInfo parsed = FormatInfo.valueOf(formatString);
//         assertEquals(10, parsed.getMax(), "FormatInfo.valueOf(\"%10.5\") parses max as 10; after parsing, getMax() must return 10.");
//     }

//     @Test
//     @DisplayName("Set max after setting a negative min")
//     void setMaxAfterNegativeMin() {
//         formatInfo.setMin(-4);
//         formatInfo.setMax(9);
//         assertEquals(9, formatInfo.getMax(), "Even when min is set to a negative number, setMax(9) should store 9 independently.");
//     }

//     @Test
//     @DisplayName("Set max to negative after setting positive min")
//     void setMaxNegativeAfterPositiveMin() {
//         formatInfo.setMin(2);
//         formatInfo.setMax(-3);
//         assertEquals(-3, formatInfo.getMax(), "After setMin(2), calling setMax(-3) must store the negative value; getMax() returns -3.");
//     }

//     @Test
//     @DisplayName("Calling getMax() on a null reference throws NullPointerException")
//     void getMaxOnNullInstanceThrowsNPE() {
//         FormatInfo nullInfo = null;
//         assertThrows(NullPointerException.class, nullInfo::getMax, "Calling getMax() on a null FormatInfo reference should throw NullPointerException.");
//     }

    @Override
    public String toString() {
        return String.format("FormatInfo[min=%d, max=%d, leftPad=%b, leftTruncate=%b]", min, max, leftPad, leftTruncate);
    }
}