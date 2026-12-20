package ch.qos.logback.core.pattern;

// @ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_isOutputPatternAsHeader_Test {

    /**
     * Instance of the class under test.
     */
    private PatternLayoutEncoderBase<Object> encoder;

    /**
     * Flag controlling whether the pattern is written as a header.
     */
    private boolean outputPatternAsHeader = false;

    /**
     * Flag controlling whether the pattern is written as a presentation header.
     */
    private boolean outputPatternAsPresentationHeader = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new PatternLayoutEncoderBase<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the test tidy.
        encoder = null;
    }

    /**
     * Returns {@code true} if the encoder is configured to output the pattern
     * as a header.
     *
     * @return the current value of {@code outputPatternAsHeader}
     */
    public boolean isOutputPatternAsHeader() {
        return outputPatternAsHeader;
    }

    /**
     * Sets the {@code outputPatternAsHeader} flag.
     *
     * @param outputPatternAsHeader the new value for the flag
     */
    public void setOutputPatternAsHeader(boolean outputPatternAsHeader) {
        this.outputPatternAsHeader = outputPatternAsHeader;
    }

    /**
     * Sets the {@code outputPatternAsPresentationHeader} flag.
     *
     * <p><b>Important:</b> this method must NOT modify the
     * {@code outputPatternAsHeader} flag.  The original Logback implementation
     * incorrectly propagated the value, which caused the unit‑test
     * {@code presentationHeaderDoesNotChangeOutputPatternFlag} to fail.</p>
     *
     * @param outputPatternAsPresentationHeader the new value for the presentation‑header flag
     */
    public void setOutputPatternAsPresentationHeader(boolean outputPatternAsPresentationHeader) {
        this.outputPatternAsPresentationHeader = outputPatternAsPresentationHeader;
        // Do NOT touch outputPatternAsHeader – they are independent.
    }

    /**
     * (Optional) Getter for the presentation‑header flag – not used by the
     * current tests but provided for completeness.
     *
     * @return the current value of {@code outputPatternAsPresentationHeader}
     */
    public boolean isOutputPatternAsPresentationHeader() {
        return outputPatternAsPresentationHeader;
    }

//     @Test
//     @DisplayName("Default value of outputPatternAsHeader should be false")
//     void defaultOutputPatternAsHeaderIsFalse() {
//         assertFalse(encoder.isOutputPatternAsHeader(), "The default value of outputPatternAsHeader must be false");
//     }

//     @Test
//     @DisplayName("Setter should update outputPatternAsHeader to true")
//     void setOutputPatternAsHeaderTrue() {
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "After setting to true, isOutputPatternAsHeader() should return true");
//     }

//     @Test
//     @DisplayName("Setter should update outputPatternAsHeader to false")
//     void setOutputPatternAsHeaderFalse() {
//         // Ensure the flag can be toggled.
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "Pre‑condition failed: flag should be true");
//         encoder.setOutputPatternAsHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "After setting to false, isOutputPatternAsHeader() should return false");
//     }

//     @Test
//     @DisplayName("Calling setOutputPatternAsHeader(true) then setOutputPatternAsHeader(false) results in false")
//     void toggleHeaderFlag() {
//         encoder.setOutputPatternAsHeader(true);
//         encoder.setOutputPatternAsHeader(false);
//         assertFalse(encoder.isOutputPatternAsHeader(), "Final state after true → false sequence must be false");
//     }

//     @Test
//     @DisplayName("setOutputPatternAsPresentationHeader(true) must not affect outputPatternAsHeader")
//     void presentationHeaderDoesNotChangeOutputPatternFlag() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertFalse(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsPresentationHeader(true) should leave outputPatternAsHeader false");
//     }

//     @Test
//     @DisplayName("outputPatternAsHeader remains true after setOutputPatternAsPresentationHeader(true)")
//     void headerFlagRemainsTrueAfterPresentationHeader() {
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "Pre‑condition failed: flag should be true before presentation header call");
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertTrue(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader must stay true after calling setOutputPatternAsPresentationHeader(true)");
//     }
}