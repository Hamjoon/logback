package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.CompressionMode;

class RollingPolicyBase_start_Test {

    /**
     * Minimal concrete subclass used only for testing the base implementation.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        protected void determineCompressionMode() {
            // No‑op for the simple test – compression mode is not relevant here.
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
            // The base class does not use this value in the simple start() implementation,
            // but the method must return a non‑null value to satisfy the contract of
            // subclasses that might rely on it.
            return "dummy.log";
        }

        @Override
        public boolean isParentPrudent() {
            return false;
        }

        @Override
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // No‑op – parent handling is outside the scope of this test.
        }

        @Override
        public void stop() {
            // No‑op – not needed for the start() test.
        }

        // -----------------------------------------------------------------
        // The abstract method required by RollingPolicy that was missing.
        // For the purposes of these tests the concrete value is irrelevant,
        // so we simply return {@code null}.
        // -----------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            return null;
        }

        // -----------------------------------------------------------------
        // The rollover() method is also abstract in RollingPolicy.  For this
        // test we provide a no‑op implementation.
        // -----------------------------------------------------------------
        @Override
        public void rollover() throws RolloverFailure {
            // No‑op – rolling is not exercised in these tests.
        }
    }

    @Test
    void start_setsStartedFlagToTrue() {
        // given
        TestRollingPolicy policy = new TestRollingPolicy();
        assertFalse(policy.isStarted(), "Policy should not be started before invoking start()");
        // when
        policy.start();
        // then
        assertTrue(policy.isStarted(), "Policy should be marked as started after invoking start()");
    }

    @Test
    void start_isIdempotent() {
        // given
        TestRollingPolicy policy = new TestRollingPolicy();
        // when
        // first call
        policy.start();
        boolean firstState = policy.isStarted();
        // second call – should have no side‑effects
        policy.start();
        // then
        assertTrue(firstState, "First start() call should set started to true");
        assertTrue(policy.isStarted(), "Second start() call should leave started as true");
    }

    @Test
    void start_doesNotAlterFileNamePattern() {
        // given: a custom pattern is set before start()
        TestRollingPolicy policy = new TestRollingPolicy();
        String customPattern = "custom-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(customPattern);
        assertEquals(customPattern, policy.getFileNamePattern(), "Pre‑condition: file name pattern must be set correctly");
        // when
        policy.start();
        // then
        assertEquals(customPattern, policy.getFileNamePattern(), "start() must not modify the file name pattern");
    }

    @Test
    void start_doesNotChangeCompressionMode() {
        // given: the default compression mode is NONE
        TestRollingPolicy policy = new TestRollingPolicy();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode(), "Pre‑condition: default compression mode should be NONE");
        // when
        policy.start();
        // then
        assertEquals(CompressionMode.NONE, policy.getCompressionMode(), "start() must not change the compression mode");
    }
}
