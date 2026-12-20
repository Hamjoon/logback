package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_4_STest {

    // Minimal concrete subclass of the abstract RollingPolicyBase
    private static class DummyRollingPolicy extends RollingPolicyBase {

        private String fileNamePattern;

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op
        }

        @Override
        public FileAppender<?> getParent() {
            return null;
        }

        // -----------------------------------------------------------------
        // Implement the abstract methods required by RollingPolicyBase
        // -----------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            // Not needed for this test
            return null;
        }

        @Override
        public String getFileNamePattern() {
            return fileNamePattern;
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            this.fileNamePattern = fileNamePattern;
        }
    }

    @Test
    public void testGetCompressionMode() {
        ContextBase context = new ContextBase();
        DummyRollingPolicy policy = new DummyRollingPolicy();
        policy.setContext(context);

        // Pattern with .gz suffix → GZ compression mode
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.gz");
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());

        // Pattern with .zip suffix → ZIP compression mode
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.zip");
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());

        // Pattern without compression suffix → NONE compression mode
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i");
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }
}
