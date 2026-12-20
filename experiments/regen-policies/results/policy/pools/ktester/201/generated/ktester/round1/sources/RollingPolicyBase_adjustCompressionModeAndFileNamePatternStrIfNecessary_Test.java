package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.util.Loader;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_adjustCompressionModeAndFileNamePatternStrIfNecessary_Test {

    private TestRollingPolicy policy;

    private MockedStatic<Loader> loaderMock;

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

        @Override
        public void setParent(FileAppender<?> appender) {
            // no‑op for the test
        }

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

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
        // By default we let the static method behave normally; each test
        // will re‑configure the mock as required.
        loaderMock = Mockito.mockStatic(Loader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid leaking it into other tests.
        loaderMock.close();
    }

    private static Stream<Arguments> warningScenarioProvider() {
        return Stream.of(// library present – no warning
        Arguments.of(CompressionMode.XZ, "logs/app-%d{yyyy-MM-dd}.log.xz", true, null), // library missing – warning expected
        Arguments.of(CompressionMode.XZ, "logs/app-%d{yyyy-MM-dd}.log.xz", false, "XZ library missing, falling back to GZ compression"));
    }

    @Test
    void whenXZLibraryMissing_compressionFallsBackToGZ_andPatternIsReplaced() {
        // GIVEN
        policy.compressionMode = CompressionMode.XZ;
        policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.xz";
        // simulate that the XZ library cannot be loaded
        loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(false);
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode should be downgraded to GZ when XZ library is absent");
        assertTrue(policy.fileNamePatternStr.endsWith(CompressionMode.GZ_SUFFIX), "File name pattern suffix should be changed to .gz");
        assertEquals("XZ library missing, falling back to GZ compression", policy.getLastWarnMessage(), "A warning about the missing XZ library must be emitted");
    }

    @Test
    void whenXZLibraryPresent_nothingChanges() {
        // GIVEN
        policy.compressionMode = CompressionMode.XZ;
        policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.xz";
        // simulate that the XZ library *is* loadable
        loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(true);
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.XZ, policy.compressionMode, "Compression mode should remain XZ when the library is available");
        assertEquals("log-%d{yyyy-MM-dd}.xz", policy.fileNamePatternStr, "File name pattern must stay unchanged");
        assertNull(policy.getLastWarnMessage(), "No warning should be emitted when the XZ library is present");
    }

    @Test
    void compressionModeNotXZ_isNoOp() {
        // GIVEN: compressionMode = NONE (any non‑XZ value) and a typical pattern
        policy.compressionMode = CompressionMode.NONE;
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log";
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.NONE, policy.compressionMode, "Compression mode must stay NONE");
        assertEquals("logs/app-%d{yyyy-MM-dd}.log", policy.fileNamePatternStr, "File name pattern must stay unchanged");
        assertNull(policy.getLastWarnMessage(), "No warning should be emitted when compression mode is not XZ");
    }

    @Test
    void compressionModeGZ_isNoOp() {
        // GIVEN: compressionMode already GZ
        policy.compressionMode = CompressionMode.GZ;
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.gz";
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must stay GZ");
        assertEquals("logs/app-%d{yyyy-MM-dd}.log.gz", policy.fileNamePatternStr, "File name pattern must stay unchanged");
        assertNull(policy.getLastWarnMessage(), "No warning should be emitted for GZ mode");
    }

    @Test
    void compressionModeNONE_withXZsuffix_isNoOp() {
        // GIVEN: compressionMode NONE but pattern already ends with .xz
        policy.compressionMode = CompressionMode.NONE;
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.xz";
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.NONE, policy.compressionMode, "Compression mode must stay NONE even if pattern ends with .xz");
        assertEquals("logs/app-%d{yyyy-MM-dd}.log.xz", policy.fileNamePatternStr, "Pattern must stay unchanged");
        assertNull(policy.getLastWarnMessage(), "No warning should be emitted when compression mode is not XZ");
    }

    @Test
    void xzLibraryPresent_nullFileNamePatternStr_isNoOp() {
        // GIVEN: XZ mode, library present, pattern is null
        policy.compressionMode = CompressionMode.XZ;
        policy.fileNamePatternStr = null;
        loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(true);
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.XZ, policy.compressionMode, "Compression mode must stay XZ when library is present");
        assertNull(policy.fileNamePatternStr, "Null pattern should remain null");
        assertNull(policy.getLastWarnMessage(), "No warning should be emitted when library is present");
    }

    @Test
    void xzLibraryMissing_nullFileNamePatternStr_fallbackToGZ() {
        // GIVEN: XZ mode, library missing, pattern null
        policy.compressionMode = CompressionMode.XZ;
        policy.fileNamePatternStr = null;
        loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(false);
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must fall back to GZ when library missing");
        assertNull(policy.fileNamePatternStr, "Null pattern should stay null after fallback");
        assertEquals("XZ library missing, falling back to GZ compression", policy.getLastWarnMessage(), "Warning must be emitted on fallback");
    }

    @Test
    void xzLibraryMissing_multipleXZOccurrences_replaceOnlyTrailingSuffix() {
        // GIVEN: pattern contains two ".xz", only the trailing one should change
        policy.compressionMode = CompressionMode.XZ;
        policy.fileNamePatternStr = "archive.xz/logs/app-%d{yyyy-MM-dd}.log.xz";
        loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(false);
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must be GZ after fallback");
        assertEquals("archive.xz/logs/app-%d{yyyy-MM-dd}.log.gz", policy.fileNamePatternStr, "Only the final .xz suffix should be replaced");
        assertEquals("XZ library missing, falling back to GZ compression", policy.getLastWarnMessage(), "Warning must be emitted on fallback");
    }

    @Test
    void xzLibraryMissing_uppercaseXZsuffix_noReplacement() {
        // GIVEN: pattern ends with uppercase .XZ – replaceSuffix is case‑sensitive
        policy.compressionMode = CompressionMode.XZ;
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.XZ";
        loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(false);
        // WHEN
        policy.invokeAdjust();
        // THEN
        assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must fall back to GZ even if suffix is uppercase");
        assertEquals("logs/app-%d{yyyy-MM-dd}.log.XZ", policy.fileNamePatternStr, "Uppercase suffix must stay unchanged");
        assertEquals("XZ library missing, falling back to GZ compression", policy.getLastWarnMessage(), "Warning must be emitted on fallback");
    }

    @ParameterizedTest
    @MethodSource("warningScenarioProvider")
    void warningEmittedOnlyOnFallback(CompressionMode initialMode, String pattern, boolean libraryLoadable, String expectedWarning) {
        // GIVEN
        policy.compressionMode = initialMode;
        policy.fileNamePatternStr = pattern;
        loaderMock.when(() -> Loader.isClassLoadable("org.tukaani.xz.XZOutputStream", policy.getContext())).thenReturn(libraryLoadable);
        // WHEN
        policy.invokeAdjust();
        // THEN
        if (libraryLoadable) {
            // No fallback – mode stays XZ, pattern unchanged
            assertEquals(CompressionMode.XZ, policy.compressionMode, "Compression mode must stay XZ when library is loadable");
            assertEquals(pattern, policy.fileNamePatternStr, "Pattern must stay unchanged when library is loadable");
        } else {
            // Fallback to GZ
            assertEquals(CompressionMode.GZ, policy.compressionMode, "Compression mode must fall back to GZ when library missing");
            assertTrue(policy.fileNamePatternStr.endsWith(CompressionMode.GZ_SUFFIX), "Pattern suffix must be changed to .gz on fallback");
        }
        assertEquals(expectedWarning, policy.getLastWarnMessage(), "Warning message must match expectation");
    }
}
