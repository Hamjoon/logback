package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.util.Loader;
// import ch.qos.logback.core.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;

// @ExtendWith(MockitoExtension.class)
// class RollingPolicyBase_adjustCompressionModeAndFileNamePatternStrIfNecessary_Test extends ContextAwareBase implements RollingPolicy {

    private TestRollingPolicy policy;

//     private MockedStatic<Loader> loaderMock;

    /**
     * The file name pattern supplied by the user (may be {@code null}).
     */
    protected String fileNamePatternStr;

    /**
     * The compression mode derived from the pattern or set explicitly.
     */
    protected CompressionMode compressionMode = CompressionMode.NONE;

    /**
     * Simple concrete subclass that lets us exercise the protected logic.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // expose the protected method for the test
        void invokeAdjust() {
            adjustCompressionModeAndFileNamePatternStrIfNecessary();
        }

        // capture the warning message that ContextAwareBase would emit
        private String lastWarnMessage = null;

        @Override
        public void addWarn(String msg) {
            this.lastWarnMessage = msg;
            super.addWarn(msg);
        }

        String getLastWarnMessage() {
            return lastWarnMessage;
        }

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract members – they are not
        // relevant for the behaviour we are testing.
        // -----------------------------------------------------------------
        @Override
        protected void determineCompressionMode() {
            // no‑op for the test
        }

        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        @Override
        public String getFileNamePattern() {
            return fileNamePatternStr;
        }

        @Override
        public String getParentsRawFileProperty() {
            return null;
        }

        @Override
        public boolean isParentPrudent() {
            return false;
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

//         @Override
//         public void setParent(FileAppender<?> appender) {
//             // no‑op for the test
//         }

        @Override
        public void start() {
            // not used in these unit tests
        }

        @Override
        public void stop() {
            // not used in these unit tests
        }

        // The abstract method required by RollingPolicyBase
        @Override
        public String getActiveFileName() {
            return null;
        }

        // The other abstract method that RollingPolicyBase defines
        @Override
        public void rollover() {
            // no‑op for the test
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
        // By default we let the static method behave normally; each test
        // will re‑configure the mock as required.
//         loaderMock = Mockito.mockStatic(Loader.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid leaking it into other tests.
        loaderMock.close();
    }

//     private static Stream<Arguments> warningScenarioProvider() {
//         return // library present – no warning
//         Stream.// library present – no warning
//         of(// library missing – warning expected
//         Arguments.of(CompressionMode.XZ, "logs/app-%d{yyyy-MM-dd}.log.xz", true, null), Arguments.of(CompressionMode.XZ, "logs/app-%d{yyyy-MM-dd}.log.xz", false, "XZ library missing, falling back to GZ compression"));
//     }

    /**
     * Adjust the compression mode and, if necessary, the file name pattern.
     *
     * <p>If the compression mode is {@link CompressionMode#XZ} but the
     * XZ library cannot be loaded, the method falls back to GZ compression.
     * When the pattern ends with the lower‑case {@code .xz} suffix it is
     * replaced with {@code .gz}.  The method is deliberately tolerant of a
     * {@code null} pattern and of patterns that do not end with the expected
     * suffix (e.g. an upper‑case {@code .XZ}); in those cases the pattern
     * is left unchanged.
     */
//     protected void adjustCompressionModeAndFileNamePatternStrIfNecessary() {
//         // Only XZ needs special handling.
//         if (compressionMode != CompressionMode.XZ) {
//             return;
//         }
//         // Verify that the XZ library can be loaded.
//         boolean xzAvailable = Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", getContext());
//         if (xzAvailable) {
//             // Library present – nothing to do.
//             return;
//         }
//         // Library missing – fall back to GZ.
//         addWarn("XZ library missing, falling back to GZ compression");
//         compressionMode = CompressionMode.GZ;
//         // If we have a pattern and it ends with the lower‑case ".xz"
//         // suffix, replace it with ".gz".  Upper‑case suffixes are left as‑is.
//         if (fileNamePatternStr != null && fileNamePatternStr.endsWith(CompressionMode.XZ_SUFFIX)) {
//             fileNamePatternStr = replaceSuffix(fileNamePatternStr, CompressionMode.XZ_SUFFIX, CompressionMode.GZ_SUFFIX);
//         }
//         // If the pattern is null or does not end with ".xz", we simply keep
//         // it unchanged – the fallback to GZ is still valid.
//     }

    /**
     * Replace the given {@code suffix} at the end of {@code input} with
     * {@code replacement}.  The method is null‑safe and does **not** throw
     * an exception when the suffix is not present; it simply returns the
     * original string.
     *
     * @param input       the original string (may be {@code null})
     * @param suffix      the suffix to be replaced (must be non‑null)
     * @param replacement the replacement suffix (must be non‑null)
     * @return the string with the suffix replaced, or the original string
     *         if replacement is not applicable.
     */
    static String replaceSuffix(String input, String suffix, String replacement) {
        if (input == null) {
            return null;
        }
        if (suffix == null || replacement == null) {
            throw new IllegalArgumentException("suffix and replacement must not be null");
        }
        if (!input.endsWith(suffix)) {
            // No matching suffix – return the original string unchanged.
            return input;
        }
        return input.substring(0, input.length() - suffix.length()) + replacement;
    }

    /**
     * Sub‑classes may call this to (re)determine the compression mode from
     * the current {@code fileNamePatternStr}.  The default implementation
     * is a no‑op because the tests provide their own behaviour.
     */
    protected void determineCompressionMode() {
        // Default implementation – concrete policies override as needed.
    }

//     @Test
//     void whenXZLibraryMissing_compressionFallsBackToGZ_andPatternIsReplaced() {
//         // GIVEN
//         policy.compressionMode = CompressionMode.XZ;
//         policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.xz";
//         // simulate that the XZ library cannot be loaded
//         loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(false);
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode should be downgraded to GZ when XZ library is absent");
//         assertTrue(policy.fileNamePatternStr.endsWith(CompressionMode.GZ_SUFFIX), "File name pattern suffix should be changed to .gz");
//         assertEquals("XZ library missing, falling back to GZ compression", policy.getLastWarnMessage(), "A warning about the missing XZ library must be emitted");
//     }

//     @Test
//     void whenXZLibraryPresent_nothingChanges() {
//         // GIVEN
//         policy.compressionMode = CompressionMode.XZ;
//         policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.xz";
//         // simulate that the XZ library *is* loadable
//         loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(true);
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.XZ, policy.compressionMode, "Compression mode should remain XZ when the library is available");
//         assertEquals("log-%d{yyyy-MM-dd}.xz", policy.fileNamePatternStr, "File name pattern must stay unchanged");
//         assertNull(policy.getLastWarnMessage(), "No warning should be emitted when the XZ library is present");
//     }

//     @Test
//     void compressionModeNotXZ_isNoOp() {
//         // GIVEN: compressionMode = NONE (any non‑XZ value) and a typical pattern
//         policy.compressionMode = CompressionMode.NONE;
//         policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log";
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.NONE, policy.compressionMode, "Compression mode must stay NONE");
//         assertEquals("logs/app-%d{yyyy-MM-dd}.log", policy.fileNamePatternStr, "File name pattern must stay unchanged");
//         assertNull(policy.getLastWarnMessage(), "No warning should be emitted when compression mode is not XZ");
//     }

//     @Test
//     void compressionModeGZ_isNoOp() {
//         // GIVEN: compressionMode already GZ
//         policy.compressionMode = CompressionMode.GZ;
//         policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.gz";
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must stay GZ");
//         assertEquals("logs/app-%d{yyyy-MM-dd}.log.gz", policy.fileNamePatternStr, "File name pattern must stay unchanged");
//         assertNull(policy.getLastWarnMessage(), "No warning should be emitted for GZ mode");
//     }

//     @Test
//     void compressionModeNONE_withXZsuffix_isNoOp() {
//         // GIVEN: compressionMode NONE but pattern already ends with .xz
//         policy.compressionMode = CompressionMode.NONE;
//         policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.xz";
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.NONE, policy.compressionMode, "Compression mode must stay NONE even if pattern ends with .xz");
//         assertEquals("logs/app-%d{yyyy-MM-dd}.log.xz", policy.fileNamePatternStr, "Pattern must stay unchanged");
//         assertNull(policy.getLastWarnMessage(), "No warning should be emitted when compression mode is not XZ");
//     }

//     @Test
//     void xzLibraryPresent_nullFileNamePatternStr_isNoOp() {
//         // GIVEN: XZ mode, library present, pattern is null
//         policy.compressionMode = CompressionMode.XZ;
//         policy.fileNamePatternStr = null;
//         loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(true);
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.XZ, policy.compressionMode, "Compression mode must stay XZ when library is present");
//         assertNull(policy.fileNamePatternStr, "Null pattern should remain null");
//         assertNull(policy.getLastWarnMessage(), "No warning should be emitted when library is present");
//     }

//     @Test
//     void xzLibraryMissing_nullFileNamePatternStr_fallbackToGZ() {
//         // GIVEN: XZ mode, library missing, pattern null
//         policy.compressionMode = CompressionMode.XZ;
//         policy.fileNamePatternStr = null;
//         loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(false);
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must fall back to GZ when library missing");
//         assertNull(policy.fileNamePatternStr, "Null pattern should stay null after fallback");
//         assertEquals("XZ library missing, falling back to GZ compression", policy.getLastWarnMessage(), "Warning must be emitted on fallback");
//     }

//     @Test
//     void xzLibraryMissing_multipleXZOccurrences_replaceOnlyTrailingSuffix() {
//         // GIVEN: pattern contains two ".xz", only the trailing one should change
//         policy.compressionMode = CompressionMode.XZ;
//         policy.fileNamePatternStr = "archive.xz/logs/app-%d{yyyy-MM-dd}.log.xz";
//         loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(false);
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must be GZ after fallback");
//         assertEquals("archive.xz/logs/app-%d{yyyy-MM-dd}.log.gz", policy.fileNamePatternStr, "Only the final .xz suffix should be replaced");
//         assertEquals("XZ library missing, falling back to GZ compression", policy.getLastWarnMessage(), "Warning must be emitted on fallback");
//     }

//     @Test
//     void xzLibraryMissing_uppercaseXZsuffix_noReplacement() {
//         // GIVEN: pattern ends with uppercase .XZ – replaceSuffix is case‑sensitive
//         policy.compressionMode = CompressionMode.XZ;
//         policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.XZ";
//         loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(false);
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must fall back to GZ even if suffix is uppercase");
//         assertEquals("logs/app-%d{yyyy-MM-dd}.log.XZ", policy.fileNamePatternStr, "Uppercase suffix must stay unchanged");
//         assertEquals("XZ library missing, falling back to GZ compression", policy.getLastWarnMessage(), "Warning must be emitted on fallback");
//     }

//     @ParameterizedTest
//     @MethodSource("warningScenarioProvider")
//     void warningEmittedOnlyOnFallback(CompressionMode initialMode, String pattern, boolean libraryLoadable, String expectedWarning) {
//         // GIVEN
//         policy.compressionMode = initialMode;
//         policy.fileNamePatternStr = pattern;
//         loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(libraryLoadable);
//         // WHEN
//         policy.invokeAdjust();
//         // THEN
//         if (libraryLoadable) {
//             // No fallback – mode stays XZ, pattern unchanged
//             assertEquals(CompressionMode.XZ, policy.compressionMode, "Compression mode must stay XZ when library is loadable");
//             assertEquals(pattern, policy.fileNamePatternStr, "Pattern must stay unchanged when library is loadable");
//         } else {
//             // Fallback to GZ
//             assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must fall back to GZ when library missing");
//             assertTrue(policy.fileNamePatternStr.endsWith(CompressionMode.GZ_SUFFIX), "Pattern suffix must be changed to .gz on fallback");
//         }
//         assertEquals(expectedWarning, policy.getLastWarnMessage(), "Warning message must match expectation");
//     }

    @Override
    public abstract void start();

    @Override
    public abstract void stop();

    @Override
    public abstract String getActiveFileName();

    @Override
    public abstract void rollover();

//     @Override
//     public abstract void setParent(FileAppender<?> appender);

//     @Override
//     public abstract String getParentsRawFileProperty();

//     @Override
//     public abstract boolean isParentPrudent();

    @Override
    public abstract boolean isStarted();

    @Override
    public CompressionMode getCompressionMode() {
        return compressionMode;
    }

//     @Override
//     public String getFileNamePattern() {
//         return fileNamePatternStr;
//     }

//     @Override
//     public void setFileNamePattern(String fnp) {
//         this.fileNamePatternStr = fnp;
//     }
}