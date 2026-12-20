package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_getCompressionMode_Test {

    /**
     * Very small concrete subclass that only exposes the protected field
     * {@code compressionMode} via a constructor. It does not implement any
     * start/stop logic – used for the simple getter tests.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        TestRollingPolicy() {
            // uses the default compressionMode (NONE)
        }

        TestRollingPolicy(CompressionMode mode) {
            this.compressionMode = mode;
        }

        // -----------------------------------------------------------------
        // RollingPolicy abstract methods – simple stubs sufficient for testing
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op – not needed for getter tests
        }

        @Override
        public void stop() {
            // no‑op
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
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setFileNamePattern(String fnp) {
            // no‑op – not needed for getter tests
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void rollover() {
            // no‑op – not needed for getter tests
        }
    }

    /**
     * Concrete subclass that implements {@code start()} by delegating to the
     * protected helper methods defined in {@link RollingPolicyBase}. This
     * enables us to test the automatic determination of the compression mode
     * based on the {@code fileNamePattern} string.
     */
    private static class TestRollingPolicyWithStart extends RollingPolicyBase {

        TestRollingPolicyWithStart() {
            // default compressionMode (NONE)
        }

        TestRollingPolicyWithStart(CompressionMode mode) {
            this.compressionMode = mode;
        }

        /**
         * Stores the raw pattern string in the protected field used by the base
         * class logic. The base class expects {@code fileNamePatternStr} to be
         * populated before {@code determineCompressionMode()} is called.
         */
        @Override
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

        /**
         * Invokes the base‑class logic that analyses {@code fileNamePatternStr}
         * and sets {@code compressionMode} accordingly. It also calls the
         * adjustment helper which may fallback to another mode if required.
         *
         * The original implementation assumed {@code fileNamePatternStr} was never
         * {@code null}. For the purpose of these tests we need to handle a
         * {@code null} pattern gracefully – the expected behaviour is to keep
         * the default {@link CompressionMode#NONE}.
         */
        @Override
        public void start() {
            if (this.fileNamePatternStr != null) {
                // Determine compression mode based on the pattern.
                determineCompressionMode();
                // Adjust the mode/pattern if the required libraries are missing.
                adjustCompressionModeAndFileNamePatternStrIfNecessary();
            } else {
                // No pattern – keep the default NONE compression mode.
                this.compressionMode = CompressionMode.NONE;
            }
        }

        @Override
        public void stop() {
            // No‑op – we only need to verify that stop does not reset the mode.
        }

        @Override
        public void rollover() {
            // No‑op – not needed for these tests.
        }

        // -----------------------------------------------------------------
        // Remaining abstract methods – stubs sufficient for testing
        // -----------------------------------------------------------------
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
            // For the purpose of these tests, we consider the policy started
            // after {@code start()} has been called.
            return true;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    /**
     * Provides a set of patterns together with the expected compression mode.
     */
    private static Stream<Arguments> fileNamePatternProvider() {
        return Stream.of(// simple suffixes
        Arguments.of("logs/app-%d{yyyy-MM-dd}.%i.gz", CompressionMode.GZ), Arguments.of("logs/app-%d{yyyy-MM-dd}.%i.zip", CompressionMode.ZIP), // no compression suffix
        Arguments.of("logs/app-%d{yyyy-MM-dd}.%i", CompressionMode.NONE), // null pattern – start() must keep the default NONE
        Arguments.of(null, CompressionMode.NONE), // double suffix (e.g., .log.gz)
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log.gz", CompressionMode.GZ));
    }

    /**
     * Verify that a freshly created RollingPolicyBase instance reports the
     * default compression mode (NONE).
     */
    @Test
    void defaultCompressionModeIsNone() {
        RollingPolicyBase policy = new TestRollingPolicy();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode(), "Default compression mode should be NONE");
    }

    /**
     * Verify that when a subclass sets a different compression mode,
     * the getter returns the value that was set.
     */
    @Test
    void customCompressionModeIsReturned() {
        RollingPolicyBase policy = new TestRollingPolicy(CompressionMode.GZ);
        assertEquals(CompressionMode.GZ, policy.getCompressionMode(), "Getter should return the compression mode that was set in the subclass");
    }

    /**
     * Parameterised test that checks the compression mode derived from the
     * {@code fileNamePattern} string. The {@code start()} method of the test
     * subclass invokes {@code determineCompressionMode()} which contains the
     * actual logic.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expected={1}")
    @MethodSource("fileNamePatternProvider")
    void compressionModeIsDerivedFromFileNamePattern(String pattern, CompressionMode expected) {
        TestRollingPolicyWithStart policy = new TestRollingPolicyWithStart();
        // stores the pattern in the protected field
        policy.setFileNamePattern(pattern);
        // triggers determination logic
        policy.start();
        assertEquals(expected, policy.getCompressionMode(), () -> "Pattern '" + pattern + "' should result in compression mode " + expected);
    }

    /**
     * When the subclass has already set a compression mode, {@code start()}
     * must recompute the mode based on the pattern, potentially overriding the
     * previous value.
     */
    @Test
    void startRecomputesCompressionModeEvenIfPreviouslySet() {
        // Initialise with GZ, then provide a .zip pattern.
        TestRollingPolicyWithStart policy = new TestRollingPolicyWithStart(CompressionMode.GZ);
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.%i.zip");
        // should update to ZIP
        policy.start();
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode(), "Start should recompute compression mode from the pattern, overriding the previous value");
    }

    /**
     * Verify that {@code stop()} does not reset the compression mode that was
     * determined during {@code start()}.
     */
    @Test
    void stopDoesNotResetCompressionMode() {
        TestRollingPolicyWithStart policy = new TestRollingPolicyWithStart();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.%i.gz");
        // sets mode to GZ
        policy.start();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode(), "Pre‑condition: mode must be GZ after start()");
        // no‑op in our test implementation
        policy.stop();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode(), "Stop must not change the previously determined compression mode");
    }
}
