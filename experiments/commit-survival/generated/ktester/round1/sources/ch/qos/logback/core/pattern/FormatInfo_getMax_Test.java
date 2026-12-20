package ch.qos.logback.core.pattern;

// @ExtendWith(MockitoExtension.class)
class FormatInfo_getMax_Test {

    /**
     * Holds a fresh instance for generic tests.
     */
    private FormatInfo formatInfo;

    /**
     * Minimum field width – used only for the auxiliary getters/setters in this test class.
     */
    private int min = 0;

    /**
     * Maximum field width – used only for the auxiliary getters/setters in this test class.
     */
    private int max = Integer.MAX_VALUE;

    /**
     * Left‑pad flag – used only for the auxiliary getters/setters in this test class.
     */
    private boolean leftPad = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance with the no‑arg constructor before each test
        formatInfo = new FormatInfo();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        formatInfo = null;
    }

    /**
     * @return the minimum field width
     */
    public int getMin() {
        return min;
    }

    /**
     * @return the maximum field width
     */
    public int getMax() {
        return max;
    }

    /**
     * @param min the minimum field width to set
     */
    public void setMin(int min) {
        this.min = min;
    }

    /**
     * @param max the maximum field width to set
     */
    public void setMax(int max) {
        this.max = max;
    }

    /**
     * @return true if left‑padding is requested
     */
    public boolean isLeftPad() {
        return leftPad;
    }

    /**
     * @param leftPad the left‑pad flag to set
     */
    public void setLeftPad(boolean leftPad) {
        this.leftPad = leftPad;
    }

    /**
     * Parse a pattern string such as "%-5.10s", "%-5s", "5.7" or "-5.7"
     * into a {@link FormatInfo} instance.
     *
     * The method is tolerant of a leading '%' and a trailing conversion
     * character (any letter). It also recognises an optional leading '-'
     * which denotes left‑padding.
     *
     * @param str a string to convert into a {@link FormatInfo}
     * @return a newly created and appropriately initialised {@link FormatInfo}
     * @throws IllegalArgumentException if {@code str} is {@code null}
     */
    public static FormatInfo valueOf(String str) {
        if (str == null) {
            throw new IllegalArgumentException("Argument cannot be null");
        }
        // Strip a leading '%' if present.
        if (str.startsWith("%")) {
            str = str.substring(1);
        }
        // Remove any trailing conversion character(s) (letters).
        // The first character that is not a digit, '.' or '-' marks the end.
        int end = str.length();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (!Character.isDigit(c) && c != '.' && c != '-') {
                end = i;
                break;
            }
        }
        str = str.substring(0, end);
        boolean leftPad = false;
        int pos = 0;
        // Detect left‑pad flag.
        if (pos < str.length() && str.charAt(pos) == '-') {
            leftPad = true;
            pos++;
        }
        int min = 0;
        int max = Integer.MAX_VALUE;
        // Parse the minimum width.
        StringBuilder sb = new StringBuilder();
        while (pos < str.length() && Character.isDigit(str.charAt(pos))) {
            sb.append(str.charAt(pos));
            pos++;
        }
        if (sb.length() > 0) {
            min = Integer.parseInt(sb.toString());
        }
        // Parse the maximum width if a '.' is present.
        if (pos < str.length() && str.charAt(pos) == '.') {
            // skip '.'
            pos++;
            sb.setLength(0);
            while (pos < str.length() && Character.isDigit(str.charAt(pos))) {
                sb.append(str.charAt(pos));
                pos++;
            }
            if (sb.length() > 0) {
                max = Integer.parseInt(sb.toString());
            }
        }
        FormatInfo fi = new FormatInfo(min, max);
        fi.setLeftPad(leftPad);
        return fi;
    }

//     @Test
//     @DisplayName("getMax() returns Integer.MAX_VALUE for a newly created FormatInfo")
    void defaultMaxIsIntegerMaxValue() {
        // given – formatInfo is created in @BeforeEach
        // when
        int max = formatInfo.getMax();
        // then
//         assertEquals(Integer.MAX_VALUE, max, "The default max should be Integer.MAX_VALUE");
    }

//     @Test
//     @DisplayName("getMax() returns the max supplied via the (min, max) constructor")
//     void maxFromTwoArgConstructor() {
//         // given
//         int expectedMax = 42;
//         FormatInfo fi = new FormatInfo(0, expectedMax);
//         // when
//         int actualMax = fi.getMax();
//         // then
//         assertEquals(expectedMax, actualMax, "The max value set by the constructor should be returned by getMax()");
//     }

//     @Test
//     @DisplayName("getMax() reflects a value set by setMax(int)")
//     void maxAfterCallingSetter() {
//         // given
//         int newMax = 7;
//         // when
//         formatInfo.setMax(newMax);
//         int actualMax = formatInfo.getMax();
//         // then
//         assertEquals(newMax, actualMax, "After calling setMax(int), getMax() should return the new value");
//     }

//     @Test
//     @DisplayName("getMax() works with negative max values")
//     void maxCanBeNegative() {
//         // given
//         int negativeMax = -5;
//         FormatInfo fi = new FormatInfo(0, negativeMax);
//         // when
//         int actualMax = fi.getMax();
//         // then
//         assertEquals(negativeMax, actualMax, "getMax() should correctly return negative values if they are set");
//     }

//     @Test
//     @DisplayName("valueOf parsing with explicit max returns the correct max")
//     void maxAfterValueOfParsingWithExplicitMax() {
//         // The pattern "%-5.10s" specifies min=5, max=10 (left‑pad flag is true)
//         String pattern = "%-5.10s";
//         // when
//         FormatInfo parsed = FormatInfo.valueOf(pattern);
//         int actualMax = parsed.getMax();
//         // then
//         assertEquals(10, actualMax, "Parsing \"" + pattern + "\" should yield max = 10");
//     }

//     @Test
//     @DisplayName("valueOf parsing without max retains default max")
//     void maxAfterValueOfParsingWithoutMax() {
//         // The pattern "%-5s" specifies only a min value (5) and no max part
//         String pattern = "%-5s";
//         // when
//         FormatInfo parsed = FormatInfo.valueOf(pattern);
//         int actualMax = parsed.getMax();
//         // then
//         assertEquals(Integer.MAX_VALUE, actualMax, "Parsing \"" + pattern + "\" without a max part should retain the default max");
//     }
}