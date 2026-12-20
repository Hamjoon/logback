package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;

// @ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_isOutputPatternAsHeader_Test {

    private PatternLayoutEncoderBase<Object> encoder;

//     @Mock
    private Layout<Object> // used in setLayout‑related tests
    mockLayout;

    /**
     * Flag indicating whether the pattern used by the encoder should be written
     * as a header in the output stream.
     */
    private boolean outputPatternAsHeader = false;

    /**
     * The pattern string (may be {@code null}).
     */
    private String pattern;

    /**
     * Optional layout supplied by the user.
     */
//     private Layout<E> layout;

//     @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test method.
        encoder = new PatternLayoutEncoderBase<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        encoder = null;
    }

    /**
     * Returns the current value of the {@code outputPatternAsHeader} flag.
     *
     * @return {@code true} if the pattern will be emitted as a header, {@code false}
     *         otherwise.
     */
    public boolean isOutputPatternAsHeader() {
        return outputPatternAsHeader;
    }

    /**
     * Sets the {@code outputPatternAsHeader} flag.
     *
     * @param outputPatternAsHeader the new flag value
     */
    public void setOutputPatternAsHeader(boolean outputPatternAsHeader) {
        this.outputPatternAsHeader = outputPatternAsHeader;
    }

    /**
     * Legacy setter used by older Logback configuration files.  It simply
     * forwards the value to {@link #setOutputPatternAsHeader(boolean)}.
     *
     * @param outputPatternAsHeader the new flag value
     */
    public void setOutputPatternAsPresentationHeader(boolean outputPatternAsHeader) {
        setOutputPatternAsHeader(outputPatternAsHeader);
    }

    /**
     * Sets the pattern string.
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    /**
     * Returns the currently configured pattern (may be {@code null}).
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Allows a {@link Layout} to be set directly.  No side‑effects on the flag.
     */
//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

    /**
     * Returns the layout that was set (may be {@code null}).
     */
//     public Layout<E> getLayout() {
//         return layout;
//     }

//     @Test
//     void defaultOutputPatternAsHeaderShouldBeFalse() {
//         boolean result = encoder.isOutputPatternAsHeader();
//         assertFalse(result, "The default value of outputPatternAsHeader must be false");
//     }

//     @Test
//     void setOutputPatternAsHeaderShouldToggleFlag() {
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "After setting to true, isOutputPatternAsHeader() should return true");
//         encoder.setOutputPatternAsHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "After setting to false, isOutputPatternAsHeader() should return false");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setOutputPatternAsPresentationHeaderShouldToggleFlag() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "setOutputPatternAsPresentationHeader(true) must set flag to true");
//         encoder.setOutputPatternAsPresentationHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "setOutputPatternAsPresentationHeader(false) must set flag to false");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void mixedSetterCalls_LastCallWins_True() {
//         encoder.setOutputPatternAsHeader(false);
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "After false then true, final flag must be true");
//     }

//     @Test
//     void mixedSetterCalls_LastCallWins_False() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         encoder.setOutputPatternAsHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "After true then false, final flag must be false");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void idempotentSetOutputPatternAsHeader_True() {
//         encoder.setOutputPatternAsHeader(true);
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsHeader(true) twice must keep flag true");
//     }

//     @Test
//     void idempotentSetOutputPatternAsHeader_False() {
//         encoder.setOutputPatternAsHeader(false);
//         encoder.setOutputPatternAsHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsHeader(false) twice must keep flag false");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void idempotentSetOutputPatternAsPresentationHeader_True() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsPresentationHeader(true) twice must keep flag true");
//     }

//     @Test
//     void idempotentSetOutputPatternAsPresentationHeader_False() {
//         encoder.setOutputPatternAsPresentationHeader(false);
//         encoder.setOutputPatternAsPresentationHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsPresentationHeader(false) twice must keep flag false");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setPatternDoesNotAffectFlag_True() {
//         encoder.setOutputPatternAsHeader(true);
//         encoder.setPattern("%d %msg");
//         assertTrue(encoder.isOutputPatternAsHeader(), "Changing pattern must not modify a true flag");
//     }

//     @Test
//     void setPatternDoesNotAffectFlag_False() {
//         encoder.setOutputPatternAsHeader(false);
//         encoder.setPattern(null);
//         assertFalse(encoder.isOutputPatternAsHeader(), "Changing pattern must not modify a false flag");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setLayoutDoesNotAffectFlag_True() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         encoder.setLayout(mockLayout);
//         assertTrue(encoder.isOutputPatternAsHeader(), "Changing layout must not modify a true flag");
//     }

//     @Test
//     void setLayoutDoesNotAffectFlag_False() {
//         encoder.setOutputPatternAsPresentationHeader(false);
//         encoder.setLayout(mockLayout);
//         assertFalse(encoder.isOutputPatternAsHeader(), "Changing layout must not modify a false flag");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void multipleMixedSetterCalls_FinalTrue() {
//         encoder.setOutputPatternAsHeader(true);
//         encoder.setOutputPatternAsPresentationHeader(false);
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "Final flag after true → false → true must be true");
//     }

//     @Test
//     void multipleMixedSetterCalls_FinalFalse() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         encoder.setOutputPatternAsHeader(false);
//         encoder.setOutputPatternAsPresentationHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "Final flag after true → false → false must be false");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void repeatedToggling_FinalFalse() {
//         encoder.setOutputPatternAsHeader(true);
//         encoder.setOutputPatternAsHeader(false);
//         encoder.setOutputPatternAsHeader(true);
//         encoder.setOutputPatternAsHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "After the described toggling sequence the final flag must be false");
//     }

//     @Test
//     void repeatedToggling_FinalTrue() {
//         encoder.setOutputPatternAsHeader(false);
//         encoder.setOutputPatternAsPresentationHeader(true);
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "After the described mixed toggling sequence the final flag must be true");
//     }
}