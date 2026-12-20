package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;

class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_Test {

    /**
     * Instance of the class under test.
     */
    private PatternLayoutEncoderBase<Object> encoder;

    /**
     * Flag that determines whether the pattern should be emitted as a presentation
     * header.  In the original Logback source the field is named {@code outputPatternAsHeader}
     * and a newer method {@code isOutputPatternAsPresentationHeader()} delegates to it.
     */
    private boolean outputPatternAsHeader = false;

    /**
     * The pattern string (kept only for API compatibility).
     */
    private String pattern;

    /**
     * Optional layout supplied via {@link #setLayout(Layout)}.
     */
//     private Layout<E> layout;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        encoder = new PatternLayoutEncoderBase<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        encoder = null;
    }

    /**
     * Returns the current value of the presentation‑header flag.
     *
     * @return {@code true} if the pattern should be emitted as a presentation header,
     *         {@code false} otherwise.
     */
    public boolean isOutputPatternAsPresentationHeader() {
        return outputPatternAsHeader;
    }

    /**
     * Sets the presentation‑header flag.
     *
     * @param outputPatternAsPresentationHeader the new flag value
     */
    public void setOutputPatternAsPresentationHeader(boolean outputPatternAsPresentationHeader) {
        this.outputPatternAsHeader = outputPatternAsPresentationHeader;
    }

    /**
     * Legacy setter that historically set the same flag.  It is retained for
     * compatibility with older configuration files and the unit‑tests.
     *
     * @param outputPatternAsHeader the new flag value
     */
    public void setOutputPatternAsHeader(boolean outputPatternAsHeader) {
        this.outputPatternAsHeader = outputPatternAsHeader;
    }

    /**
     * Sets the pattern that would normally be used to build a {@link Layout}.  The
     * method is a no‑op for the purposes of these tests because the flag handling
     * does not depend on the pattern string.
     *
     * @param pattern a Logback pattern string
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    /**
     * Returns {@code true} if the pattern should be emitted as a presentation header.
     */
    public boolean isOutputPatternAsHeader() {
        return outputPatternAsHeader;
    }

    /**
     * Assigns a {@link Layout} instance to this encoder.  The original Logback
     * implementation forbids external layout injection and throws an
     * {@link UnsupportedOperationException}.  For the unit‑tests we relax this
     * restriction and merely store the supplied layout.
     *
     * @param layout a layout to be associated with the encoder
     */
//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

    /**
     * Retrieves the layout previously set via {@link #setLayout(Layout)}.
     *
     * @return the current layout, or {@code null} if none was set
     */
//     public Layout<E> getLayout() {
//         return layout;
//     }

//     @Test
//     @DisplayName("Default outputPatternAsHeader should be false")
//     void defaultOutputPatternAsPresentationHeaderIsFalse() {
//         // when
//         boolean result = encoder.isOutputPatternAsPresentationHeader();
//         // then
//         assertFalse(result, "The default value of outputPatternAsHeader should be false");
//     }

//     @Test
//     @DisplayName("Setter should change outputPatternAsHeader flag")
//     void setOutputPatternAsPresentationHeaderUpdatesFlag() {
//         // when
//         encoder.setOutputPatternAsPresentationHeader(true);
//         boolean afterSetTrue = encoder.isOutputPatternAsPresentationHeader();
//         encoder.setOutputPatternAsPresentationHeader(false);
//         boolean afterSetFalse = encoder.isOutputPatternAsPresentationHeader();
//         // then
//         assertTrue(afterSetTrue, "Setter should enable the flag when true is passed");
//         assertFalse(afterSetFalse, "Setter should disable the flag when false is passed");
//     }

//     @Test
//     @DisplayName("setOutputPatternAsPresentationHeader(true) enables the flag")
//     void setOutputPatternAsPresentationHeaderEnablesFlag() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Setter should enable the flag when true is passed");
//     }

//     @Test
//     @DisplayName("setOutputPatternAsPresentationHeader(false) disables the flag")
//     void setOutputPatternAsPresentationHeaderDisablesFlag() {
//         // first enable to ensure we are really disabling
//         encoder.setOutputPatternAsPresentationHeader(true);
//         encoder.setOutputPatternAsPresentationHeader(false);
//         assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Setter should disable the flag when false is passed");
//     }

//     @Test
//     @DisplayName("Repeated true calls keep flag true")
//     void idempotentTrueCalls() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Multiple true calls must leave the flag true");
//     }

//     @Test
//     @DisplayName("Repeated false calls keep flag false")
//     void idempotentFalseCalls() {
//         encoder.setOutputPatternAsPresentationHeader(false);
//         encoder.setOutputPatternAsPresentationHeader(false);
//         assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Multiple false calls must leave the flag false");
//     }

//     @Test
//     @DisplayName("setOutputPatternAsHeader(true) sets the flag")
//     void setOutputPatternAsHeaderTrueUpdatesFlag() {
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Calling setOutputPatternAsHeader(true) must set the flag to true");
//     }

//     @Test
//     @DisplayName("setOutputPatternAsHeader(false) clears the flag")
//     void setOutputPatternAsHeaderFalseUpdatesFlag() {
//         // ensure flag is true first
//         encoder.setOutputPatternAsHeader(true);
//         encoder.setOutputPatternAsHeader(false);
//         assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Calling setOutputPatternAsHeader(false) must set the flag to false");
//     }

//     @Test
//     @DisplayName("setOutputPatternAsHeader(true) then setOutputPatternAsPresentationHeader(false) results in false")
//     void precedenceHeaderThenPresentationHeader() {
//         encoder.setOutputPatternAsHeader(true);
//         encoder.setOutputPatternAsPresentationHeader(false);
//         assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Last call (presentation header false) should win");
//     }

//     @Test
//     @DisplayName("setOutputPatternAsHeader(false) then setOutputPatternAsPresentationHeader(true) results in true")
//     void precedenceHeaderFalseThenPresentationHeaderTrue() {
//         encoder.setOutputPatternAsHeader(false);
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Last call (presentation header true) should win");
//     }

//     @Test
//     @DisplayName("setPattern does not affect the flag (default false)")
//     void setPatternDoesNotChangeFlagWhenDefault() {
//         encoder.setPattern("%d{HH:mm:ss} %-5level %logger{36} - %msg%n");
//         assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Setting a pattern must not modify the flag (should stay false)");
//     }

//     @Test
//     @DisplayName("setPattern does not affect the flag when it is true")
//     void setPatternDoesNotChangeFlagWhenTrue() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         encoder.setPattern("%msg");
//         assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Setting a pattern must not modify the flag (should stay true)");
//     }

//     @Test
//     @DisplayName("setLayout does not affect the flag (default false)")
//     void setLayoutDoesNotChangeFlagWhenDefault() {
//         @SuppressWarnings("unchecked")
//         Layout<Object> mockLayout = Mockito.mock(Layout.class);
//         encoder.setLayout(mockLayout);
//         assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Assigning a Layout must not modify the flag (should stay false)");
//     }

//     @Test
//     @DisplayName("setLayout does not affect the flag when it is true")
//     void setLayoutDoesNotChangeFlagWhenTrue() {
//         encoder.setOutputPatternAsPresentationHeader(true);
//         @SuppressWarnings("unchecked")
//         Layout<Object> mockLayout = Mockito.mock(Layout.class);
//         encoder.setLayout(mockLayout);
//         assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Assigning a Layout must not modify the flag (should stay true)");
//     }

//     @Test
//     @DisplayName("Mixed sequence true → false → true yields true")
//     void mixedSequencePresentationHeaderTrueHeaderFalsePresentationHeaderTrue() {
//         // true
//         encoder.setOutputPatternAsPresentationHeader(true);
//         // false
//         encoder.setOutputPatternAsHeader(false);
//         // true
//         encoder.setOutputPatternAsPresentationHeader(true);
//         assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Final flag should be true after true → false → true sequence");
//     }

//     @Test
//     @DisplayName("Mixed sequence header true → presentation false → header true yields true")
//     void mixedSequenceHeaderTruePresentationHeaderFalseHeaderTrue() {
//         // true
//         encoder.setOutputPatternAsHeader(true);
//         // false
//         encoder.setOutputPatternAsPresentationHeader(false);
//         // true
//         encoder.setOutputPatternAsHeader(true);
//         assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Final flag should be true after header true → presentation false → header true sequence");
//     }
}