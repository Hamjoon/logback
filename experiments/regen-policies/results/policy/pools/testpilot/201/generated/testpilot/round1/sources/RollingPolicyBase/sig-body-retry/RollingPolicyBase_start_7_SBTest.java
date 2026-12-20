package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBase_start_7_SBTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} that provides
     * dummy implementations for all abstract methods. The implementations return
     * {@code null} or do nothing because the test only verifies the {@code start()}
     * behaviour (i.e. the {@code isStarted()} flag).
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() {
            // No‑op for test purposes.
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public CompressionMode getCompressionMode() {
            return null;
        }

        @Override
        public FileNamePattern getFileNamePattern() {
            return null;
        }

        // The parent setter is already concrete in RollingPolicyBase, but we expose it
        // here for clarity.
        @Override
        public void setParent(FileAppender<?> parent) {
            super.setParent(parent);
        }
    }

    /**
     * A very small {@link FileAppender} implementation used only to satisfy the
     * parent‑required check inside {@link RollingPolicyBase#start()}.
     */
    private static class DummyAppender<E> extends FileAppender<E> {
        @Override
        protected void append(E eventObject) {
            // No‑op – we never actually log anything in this test.
        }
    }

    @Test
    public void testStart() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Before start the policy must not be marked as started.
        assertFalse("Policy should not be started before start() is called", policy.isStarted());

        // Provide a dummy parent so that RollingPolicyBase.start() can succeed.
        policy.setParent(new DummyAppender<>());

        // Invoke the method under test.
        policy.start();

        // After start the internal started flag should be true.
        assertTrue("Policy should be started after start() is called", policy.isStarted());
    }
}
