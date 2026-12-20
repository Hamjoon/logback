package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_STest {

    // Simple concrete subclass that exposes the protected method
    private static class TestRollingPolicy extends RollingPolicyBase {
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        ContextBase context = new ContextBase();
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setContext(context);

        // ---- GZIP case ----
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.gz", context));
        policy.invokeDetermineCompressionMode();
        assertEquals("Compression mode should be GZ for .gz pattern",
                CompressionMode.GZ, policy.getCompressionMode());

        // ---- ZIP case ----
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.zip", context));
        policy.invokeDetermineCompressionMode();
        assertEquals("Compression mode should be ZIP for .zip pattern",
                CompressionMode.ZIP, policy.getCompressionMode());

        // ---- No compression case ----
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.log", context));
        policy.invokeDetermineCompressionMode();
        assertEquals("Compression mode should be NONE when pattern has no compression suffix",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
