package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_STest {

    // Concrete subclass that exposes the protected method and state
    private static class TestRollingPolicy extends RollingPolicyBase<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op for test
        }

        @Override
        public FileAppender<?> getParent() {
            return null;
        }

        /** expose the protected method */
        public void callDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        /** expose the protected field */
        public CompressionMode getCompressionMode() {
            return this.compressionMode;
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        ContextBase context = new ContextBase();
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setContext(context);

        // .gz suffix → GZ
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.gz", context));
        policy.callDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());

        // .zip suffix → ZIP
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.zip", context));
        policy.callDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());

        // no compression suffix → NONE
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.log", context));
        policy.callDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }
}
