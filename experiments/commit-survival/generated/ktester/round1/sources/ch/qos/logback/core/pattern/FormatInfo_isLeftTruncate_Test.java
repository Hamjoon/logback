package ch.qos.logback.core.pattern;

// @TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FormatInfo_isLeftTruncate_Test {

    private FormatInfo formatInfo;

    /**
     * Minimum field width (default 0).
     */
    private int min = 0;

    /**
     * Maximum field width (default Integer.MAX_VALUE).
     */
    private int max = Integer.MAX_VALUE;

    /**
     * Pad on the left (default false).
     */
    private boolean leftPad = false;

    /**
     * Truncate on the left (default true).
     */
    private boolean leftTruncate = true;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        formatInfo = new FormatInfo();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required).
        formatInfo = null;
    }

//     private static Stream<Arguments> provideValueOfScenarios() {
//         return Stream.of(Arguments.of("Pattern without '-' defaults leftTruncate true", "5", true), Arguments.of("Pattern with only max defaults leftTruncate true", ".7", true), Arguments.of("Pattern with min and max defaults leftTruncate true", "5.7", true), Arguments.of("Pattern with leading '-' sets leftTruncate false", "-5.7", false), Arguments.of("Pattern with leading '-' and only max sets leftTruncate false", "-.7", false));
//     }

    /* -----------------------------------------------------------------
     *  Getters / Setters
     * ----------------------------------------------------------------- */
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
     * Parse a string such as "5", ".7", "5.7" or "-5.7" into a {@link FormatInfo}
     * instance.
     *
     * <ul>
     *   <li>If the pattern starts with a leading '-', {@code leftTruncate} is set to {@code false}
     *       and the '-' is stripped before further processing.</li>
     *   <li>The part before a '.' (if any) defines {@code min}.</li>
     *   <li>The part after a '.' (if any) defines {@code max}.</li>
     *   <li>Missing parts are left at their default values.</li>
     * </ul>
     *
     * @param str pattern to parse
     * @return a newly created {@link FormatInfo}
     * @throws IllegalArgumentException if the pattern cannot be parsed
     */
    public static FormatInfo valueOf(String str) {
        if (str == null) {
            throw new IllegalArgumentException("Pattern string cannot be null");
        }
        // default
        boolean leftTruncate = true;
        String work = str.trim();
        // Detect leading '-'
        if (work.startsWith("-")) {
            leftTruncate = false;
            // remove the leading '-'
            work = work.substring(1);
        }
        int min = 0;
        int max = Integer.MAX_VALUE;
        // Split on the first '.'
        int dotIdx = work.indexOf('.');
        if (dotIdx >= 0) {
            String minPart = work.substring(0, dotIdx);
            String maxPart = work.substring(dotIdx + 1);
            if (!minPart.isEmpty()) {
                min = Integer.parseInt(minPart);
            }
            if (!maxPart.isEmpty()) {
                max = Integer.parseInt(maxPart);
            }
        } else {
            // No dot – the whole string (if any) is the min part
            if (!work.isEmpty()) {
                min = Integer.parseInt(work);
            }
        }
        return new FormatInfo(min, max, false, leftTruncate);
    }

//     @Test
//     @DisplayName("Default constructor should set leftTruncate to true")
    void defaultConstructor_leftTruncateIsTrue() {
        // given – formatInfo is created in @BeforeEach using the no‑arg constructor
        // when
        boolean result = formatInfo.isLeftTruncate();
        // then
//         assertTrue(result, "leftTruncate should be true by default");
    }

//     @Test
//     @DisplayName("Three‑arg constructor should honour supplied leftTruncate value")
//     void threeArgConstructor_respectsLeftTruncateParameter() {
//         // given
//         int min = 5;
//         int max = 10;
//         boolean leftPad = false;
//         boolean leftTruncate = false;
//         FormatInfo customInfo = new FormatInfo(min, max, leftPad, leftTruncate);
//         // when
//         boolean result = customInfo.isLeftTruncate();
//         // then
//         assertFalse(result, "leftTruncate should reflect the value passed to the constructor");
//     }

//     @Test
//     @DisplayName("Setter should change leftTruncate value")
//     void setLeftTruncate_changesValue() {
//         // given – default is true
//         assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default must be true");
//         // when
//         formatInfo.setLeftTruncate(false);
//         // then
//         assertFalse(formatInfo.isLeftTruncate(), "setter should update leftTruncate to false");
//         // when – set back to true
//         formatInfo.setLeftTruncate(true);
//         // then
//         assertTrue(formatInfo.isLeftTruncate(), "setter should update leftTruncate back to true");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideDefaultAndSetterScenarios")
//     void defaultAndSetterScenarios(String description, Runnable setup, boolean expected) {
//         setup.run();
//         assertEquals(expected, formatInfo.isLeftTruncate(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideMultipleStateChangeScenarios")
//     void multipleStateChangeScenarios(String description, Runnable actions, boolean expected) {
//         actions.run();
//         assertEquals(expected, formatInfo.isLeftTruncate(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideLeftPadInteractionScenarios")
//     void leftPadInteractionScenarios(String description, Runnable actions, boolean expected) {
//         actions.run();
//         assertEquals(expected, formatInfo.isLeftTruncate(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideValueOfScenarios")
//     void valueOfScenarios(String description, String pattern, boolean expected) {
//         FormatInfo parsed = FormatInfo.valueOf(pattern);
//         assertEquals(expected, parsed.isLeftTruncate(), () -> description + " (pattern: \"" + pattern + "\")");
//     }

//     @Test
//     @DisplayName("Parse \"10.5\" then override leftTruncate to false")
//     void valueOf_thenOverrideLeftTruncate() {
//         FormatInfo fi = FormatInfo.valueOf("10.5");
//         assertTrue(fi.isLeftTruncate(), "Parsed format should initially have leftTruncate = true");
//         fi.setLeftTruncate(false);
//         assertFalse(fi.isLeftTruncate(), "After overriding, leftTruncate must be false");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideResetScenarios")
//     void resetScenarios(String description, Runnable actions, boolean expected) {
//         actions.run();
//         assertEquals(expected, formatInfo.isLeftTruncate(), description);
//     }

    // -----------------------------------------------------------------
    @Override
    public String toString() {
        return "FormatInfo[min=" + min + ", max=" + max + ", leftPad=" + leftPad + ", leftTruncate=" + leftTruncate + "]";
    }
}