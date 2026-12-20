package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_getCompressionMode_Test {

    private TestRollingPolicy policy;

    /**
     * Simple concrete implementation that only adds a public setter for the
     * protected {@code compressionMode} field.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /**
         * Expose a public setter for the protected {@code compressionMode} field.
         */
        void setCompressionMode(CompressionMode mode) {
            this.compressionMode = mode;
        }

        // Minimal implementations required by the {@link RollingPolicy} interface.
        @Override
        public void start() {
            /* no‑op */
        }

        @Override
        public void stop() {
            /* no‑op */
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            /* no‑op */
        }

        @Override
        public String getFileNamePattern() {
            return null;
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
        public void setFileNamePattern(String fnp) {
            /* no‑op */
        }

        @Override
        protected void determineCompressionMode() {
            /* no‑op */
        }

        // The abstract method from RollingPolicy that was missing.
        @Override
        public String getActiveFileName() {
            return null;
        }

        // The abstract rollover method required by RollingPolicy.
        @Override
        public void rollover() {
            /* no‑op */
        }
    }

    /**
     * Concrete subclass that *does not* override {@code determineCompressionMode()},
     * allowing us to test the real logic that inspects the file‑name pattern.
     */
    private static class DeterminationPolicy extends RollingPolicyBase {

        /**
         * Public wrapper that invokes the protected super implementation.
         */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        // Store the pattern string – the base class uses this field internally.
        @Override
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

        // The remaining abstract members are irrelevant for these tests.
        @Override
        public void start() {
            /* no‑op */
        }

        @Override
        public void stop() {
            /* no‑op */
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            /* no‑op */
        }

        @Override
        public String getFileNamePattern() {
            return this.fileNamePatternStr;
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
        public String getActiveFileName() {
            return null;
        }

        // Implement the required rollover method.
        @Override
        public void rollover() {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test.
        policy = null;
    }

    /**
     * Supplies pattern / expected‑mode pairs for the parameterized test.
     */
//     private static Stream<Arguments> compressionModePatternProvider() {
//         return Stream.of(Arguments.of("log-%d{yyyy-MM-dd}.gz", CompressionMode.GZIP), Arguments.of("log-%d{yyyy-MM-dd}.zip", CompressionMode.ZIP), Arguments.of("log-%d{yyyy-MM-dd}.log", CompressionMode.NONE), // Additional edge cases can be added here if desired.
//         Arguments.of("archive.gz", CompressionMode.GZIP), Arguments.of("archive.zip", CompressionMode.ZIP), Arguments.of("plainfile", CompressionMode.NONE));
//     }

    @Test
    @DisplayName("Default compression mode should be NONE")
    void defaultCompressionModeIsNone() {
        // given – a freshly constructed policy (setup in @BeforeEach)
        // when
        CompressionMode mode = policy.getCompressionMode();
        // then
        assertEquals(CompressionMode.NONE, mode, "The default compression mode must be CompressionMode.NONE");
    }

//     @Test
//     @DisplayName("Compression mode setter should affect getter")
//     void setCompressionModeChangesGetterResult() {
//         // given
//         CompressionMode expected = CompressionMode.GZIP;
//         policy.setCompressionMode(expected);
//         // when
//         CompressionMode actual = policy.getCompressionMode();
//         // then
//         assertEquals(expected, actual, "Getter should return the compression mode that was set via the subclass setter");
//     }

    @Test
    @DisplayName("Manual assignment of protected field is reflected by getter")
    void manualFieldAssignmentIsReflected() {
        // given – directly assign the protected field via the subclass setter
        policy.setCompressionMode(CompressionMode.ZIP);
        // when
        CompressionMode actual = policy.getCompressionMode();
        // then
        assertEquals(CompressionMode.ZIP, actual, "Getter must return the value that was manually assigned to the field");
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expected={1}")
    @MethodSource("compressionModePatternProvider")
    @DisplayName("determineCompressionMode() sets mode based on file name pattern")
    void compressionModeBasedOnPattern(String pattern, CompressionMode expected) {
        // given – a fresh DeterminationPolicy instance
        DeterminationPolicy dp = new DeterminationPolicy();
        dp.setFileNamePattern(pattern);
        // when – invoke the real protected logic
        dp.invokeDetermineCompressionMode();
        // then – the getter must reflect the expected mode
        assertEquals(expected, dp.getCompressionMode(), () -> String.format("Pattern '%s' should result in CompressionMode.%s", pattern, expected));
    }
}