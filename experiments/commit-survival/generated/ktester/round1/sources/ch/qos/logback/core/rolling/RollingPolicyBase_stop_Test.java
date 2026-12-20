package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class RollingPolicyBase_stop_Test {

    /* -------------------------------------------------------------
     *  Minimal concrete subclass used for the majority of tests.
     * ------------------------------------------------------------- */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        protected void determineCompressionMode() {
            // no‑op for most tests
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
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // no‑op for test
        }

        @Override
        public void start() {
            // Simulate a successful start by setting the private `started` flag.
            setStartedFlag(true);
        }

        /**
         * Helper that flips the private `started` flag via reflection.
         */
        protected void setStartedFlag(boolean value) {
            try {
                Field f = RollingPolicyBase.class.getDeclaredField("started");
                f.setAccessible(true);
                f.set(this, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /* -------------------------------------------------------------
         *  RollingPolicyBase has an abstract {@code getActiveFileName()}.
         *  For the purpose of these tests we can return {@code null}.
         * ------------------------------------------------------------- */
        @Override
        public String getActiveFileName() {
            return null;
        }

        /* -------------------------------------------------------------
         *  RollingPolicyBase also declares an abstract {@code rollover()}.
         *  The test suite does not need any rolling behaviour, so we
         *  provide a no‑op implementation.
         * ------------------------------------------------------------- */
        @Override
        public void rollover() {
            // no‑op for test purposes
        }
    }

    /* -------------------------------------------------------------
     *  Subclass that also changes the compression mode during start().
     * ------------------------------------------------------------- */
    private static class TestRollingPolicyWithCompression extends TestRollingPolicy {

        @Override
        protected void determineCompressionMode() {
            // Simulate a policy that decides to use GZIP compression.
            try {
                Field f = RollingPolicyBase.class.getDeclaredField("compressionMode");
                f.setAccessible(true);
                // Use valueOf to avoid compile‑time dependency on the exact constant name.
                CompressionMode gzipMode = CompressionMode.valueOf("GZIP");
                f.set(this, gzipMode);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public void start() {
            // First determine the compression mode, then mark as started.
            determineCompressionMode();
            setStartedFlag(true);
        }
    }

    @Test
    @DisplayName("stop() should leave the policy in a non‑started state")
    void stopLeavesPolicyNotStarted() {
        // given
        TestRollingPolicy policy = new TestRollingPolicy();
        // pre‑condition: the policy is not started
        assertFalse(policy.isStarted(), "Policy should be not started before stop()");
        // when
        policy.stop();
        // then
        assertFalse(policy.isStarted(), "Policy should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() can be called multiple times without side effects")
    void stopIsIdempotent() {
        // given
        TestRollingPolicy policy = new TestRollingPolicy();
        // when
        // first call
        policy.stop();
        // second call
        policy.stop();
        // then
        assertFalse(policy.isStarted(), "Policy should be not started after multiple stop() calls");
    }

    @Test
    @DisplayName("stop() resets the started flag after a successful start")
    void stopResetsStartedFlagAfterStart() {
        // given
        TestRollingPolicy policy = new TestRollingPolicy();
        // simulate a successful start
        policy.start();
        assertTrue(policy.isStarted(), "Pre‑condition: policy must be started");
        // when
        policy.stop();
        // then
        assertFalse(policy.isStarted(), "Policy should not be started after stop()");
    }

    @Test
    @DisplayName("policy can be started again after a stop")
    void restartAfterStop() {
        // given
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started initially");
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped");
        // when
        // start again
        policy.start();
        // then
        assertTrue(policy.isStarted(), "Policy should be started again after second start()");
    }

    @Test
    @DisplayName("stop() does not alter configuration getters (file name pattern & compression mode)")
    void gettersUnchangedAfterStop() {
        // given
        TestRollingPolicyWithCompression policy = new TestRollingPolicyWithCompression();
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(pattern);
        // this also sets compressionMode to GZIP
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started");
        CompressionMode gzipMode = CompressionMode.valueOf("GZIP");
        assertEquals(gzipMode, policy.getCompressionMode(), "Compression mode should be GZIP after start()");
        assertEquals(pattern, policy.getFileNamePattern(), "File name pattern should be the one that was set");
        // when
        policy.stop();
        // then – getters must retain their values
        assertFalse(policy.isStarted(), "Policy should be stopped");
        assertEquals(gzipMode, policy.getCompressionMode(), "Compression mode must remain GZIP after stop()");
        assertEquals(pattern, policy.getFileNamePattern(), "File name pattern must remain unchanged after stop()");
    }

    @Test
    @DisplayName("stop() safely handles a freshly instantiated policy (no exception)")
    void stopOnFreshInstanceDoesNotThrow() {
        // given
        TestRollingPolicy policy = new TestRollingPolicy();
        // when / then
        assertDoesNotThrow(policy::stop, "Calling stop() on a never‑started policy must not throw");
    }
}
