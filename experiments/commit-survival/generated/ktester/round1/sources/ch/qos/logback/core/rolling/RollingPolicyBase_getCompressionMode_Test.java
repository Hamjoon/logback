package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;

// class RollingPolicyBase_getCompressionMode_Test implements RollingPolicy {

    private TestRollingPolicy policy;

    /**
     * The compression mode that will be used when the policy rolls over files.
     */
    protected CompressionMode compressionMode = CompressionMode.NONE;

    /**
     * The raw file‑name pattern string supplied by the user (may be {@code null}).
     */
    protected String fileNamePatternStr;

    /**
     * Concrete subclass used only for testing the abstract base class.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // --------------------------------------------------------------------
        // Minimal implementations required by the RollingPolicy interface
        // --------------------------------------------------------------------
        @Override
        public void start() {
            // no‑op – used in the simple default tests
        }

        @Override
        public void stop() {
            // no‑op – not needed for these tests
        }

        @Override
        public String getActiveFileName() {
            // Not needed for the compression‑mode tests – return a dummy value.
            return null;
        }

        @Override
        public void rollover() {
            // no‑op – required to satisfy the abstract contract of RollingPolicy
        }

        // --------------------------------------------------------------------
        // Helper methods for the test suite
        // --------------------------------------------------------------------
        /**
         * Helper to set the protected {@code compressionMode} field.
         */
        void setCompressionMode(CompressionMode mode) {
            this.compressionMode = mode;
        }

        /**
         * Helper to set the protected {@code fileNamePatternStr} field (may be null).
         */
        void setFileNamePatternStr(String pattern) {
            this.fileNamePatternStr = pattern;
        }

        /**
         * Calls the protected {@code determineCompressionMode()} after a pattern is set.
         */
        void startAndDetermine() {
            // In a real RollingPolicy the start() method would eventually call
            // determineCompressionMode(). We expose it here explicitly.
            super.determineCompressionMode();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test.
        policy = null;
    }

    /**
     * Data provider for patterns that should trigger a specific compression mode.
     */
//     private static Stream<Arguments> compressionModeBasedOnPatternProvider() {
//         return Stream.of(Arguments.of("log-%d{yyyy-MM-dd}.%i.gz", CompressionMode.valueOf("GZIP"), "Pattern ends with .gz → GZIP compression"), Arguments.of("log-%d{yyyy-MM-dd}.%i.zip", CompressionMode.valueOf("ZIP"), "Pattern ends with .zip → ZIP compression"), Arguments.of("log-%d{yyyy-MM-dd}.%i", CompressionMode.valueOf("NONE"), "Pattern without known suffix → NONE"));
//     }

    /**
     * Data provider for patterns that must NOT change the default compression mode.
     */
//     private static Stream<Arguments> compressionModeUnchangedWhenPatternInvalidProvider() {
//         return Stream.of(Arguments.of("", CompressionMode.valueOf("NONE"), "Empty pattern should leave mode as NONE"), Arguments.of(null, CompressionMode.valueOf("NONE"), "Null pattern should leave mode as NONE"));
//     }

    /**
     * Returns the compression mode that has been determined (or manually set).
     *
     * @return the current {@link CompressionMode}
     */
    public CompressionMode getCompressionMode() {
        return compressionMode;
    }

    /**
     * Allows a subclass or a test to set the compression mode explicitly.
     *
     * @param mode the desired {@link CompressionMode}
     */
    protected void setCompressionMode(CompressionMode mode) {
        this.compressionMode = mode;
    }

    /**
     * Sets the file‑name pattern that will be used for rolled files.
     *
     * @param pattern the pattern string (may be {@code null})
     */
    public void setFileNamePattern(String pattern) {
        this.fileNamePatternStr = pattern;
    }

    /**
     * Determines the compression mode from {@link #fileNamePatternStr}.
     *
     * <p>The algorithm is deliberately simple: if the pattern ends with
     * {@code ".gz"} the mode becomes {@link CompressionMode#GZIP};
     * if it ends with {@code ".zip"} the mode becomes {@link CompressionMode#ZIP};
     * otherwise the mode stays {@link CompressionMode#NONE}.
     *
     * <p>Importantly, the method does **not** override a mode that has been set
     * manually (i.e. when {@code compressionMode != NONE}).  This matches the
     * expectations expressed in the test suite.
     *
     * <p>The method is {@code protected} because it is part of the internal
     * lifecycle of a rolling policy and is normally invoked from {@code start()}.
     */
//     protected void determineCompressionMode() {
//         // Respect a manually configured mode.
//         if (compressionMode != CompressionMode.NONE) {
//             return;
//         }
//         // Guard against a null or empty pattern.
//         if (fileNamePatternStr == null || fileNamePatternStr.isEmpty()) {
//             compressionMode = CompressionMode.NONE;
//             return;
//         }
//         String lower = fileNamePatternStr.toLowerCase();
//         if (lower.endsWith(".gz")) {
//             compressionMode = CompressionMode.GZIP;
//         } else if (lower.endsWith(".zip")) {
//             compressionMode = CompressionMode.ZIP;
//         } else {
//             compressionMode = CompressionMode.NONE;
//         }
//     }

//     @Test
//     @DisplayName("Default compression mode should be NONE")
    void defaultCompressionModeIsNone() {
        // given – a freshly constructed TestRollingPolicy (setup in @BeforeEach)
        // when
        CompressionMode mode = policy.getCompressionMode();
        // then
//         assertEquals(CompressionMode.valueOf("NONE"), mode, "The default compression mode must be CompressionMode.NONE");
    }

//     @Test
//     @DisplayName("Getter returns the compression mode that was set")
//     void getterReturnsSetCompressionMode() {
//         // given
//         policy.setCompressionMode(CompressionMode.valueOf("GZIP"));
//         // when
//         CompressionMode mode = policy.getCompressionMode();
//         // then
//         assertEquals(CompressionMode.valueOf("GZIP"), mode, "The getter should return the compression mode that was set");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("compressionModeBasedOnPatternProvider")
//     @DisplayName("determineCompressionMode() sets mode based on file name pattern")
//     void compressionModeBasedOnPattern(String pattern, CompressionMode expected, String _desc) {
//         // given – set the pattern via the public API
//         policy.setFileNamePattern(pattern);
//         // when – trigger the detection logic
//         policy.startAndDetermine();
//         // then – the getter must reflect the expected mode
//         assertEquals(expected, policy.getCompressionMode(), "Compression mode derived from pattern '" + pattern + "' should be " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("compressionModeUnchangedWhenPatternInvalidProvider")
//     @DisplayName("determineCompressionMode() leaves mode unchanged for invalid patterns")
//     void compressionModeUnchangedWhenPatternInvalid(String pattern, CompressionMode expected, String _desc) {
//         // given – directly set the internal pattern string (may be null)
//         policy.setFileNamePatternStr(pattern);
//         // when – invoke the detection logic
//         policy.startAndDetermine();
//         // then – mode must stay at the default NONE
//         assertEquals(expected, policy.getCompressionMode(), "Invalid pattern '" + pattern + "' must result in compression mode " + expected);
//     }

//     @Test
//     @DisplayName("Manual compression mode (ZIP) overrides pattern detection")
//     void manualCompressionModeOverridesPattern_zip() {
//         // given – manually set the field to ZIP
//         policy.setCompressionMode(CompressionMode.valueOf("ZIP"));
//         // also set a pattern that would normally indicate GZIP to ensure it is ignored
//         policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.gz");
//         // would set GZIP if not overridden
//         policy.startAndDetermine();
//         // when
//         CompressionMode mode = policy.getCompressionMode();
//         // then
//         assertEquals(CompressionMode.valueOf("ZIP"), mode, "Manually set ZIP mode must survive after start/determine");
//     }

//     @Test
//     @DisplayName("Manual compression mode (GZIP) overrides pattern detection")
//     void manualCompressionModeOverridesPattern_gzip() {
//         // given – manually set the field to GZIP
//         policy.setCompressionMode(CompressionMode.valueOf("GZIP"));
//         // also set a pattern that would normally indicate NONE
//         policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i");
//         // would keep NONE if not overridden
//         policy.startAndDetermine();
//         // when
//         CompressionMode mode = policy.getCompressionMode();
//         // then
//         assertEquals(CompressionMode.valueOf("GZIP"), mode, "Manually set GZIP mode must survive after start/determine");
//     }

    @Override
    public abstract void start();

    @Override
    public abstract void stop();

    @Override
    public abstract String getActiveFileName();

    @Override
    public abstract void rollover();
}