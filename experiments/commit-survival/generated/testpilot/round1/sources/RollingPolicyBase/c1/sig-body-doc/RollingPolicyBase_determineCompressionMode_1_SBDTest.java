package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_SBDTest {

    /**
     * A minimal concrete subclass of {@link RollingPolicyBase} so that we can
     * invoke the protected {@code determineCompressionMode()} method.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testDetermineCompressionMode() throws Exception {
        // Mock Logback context – required by FileNamePattern
        Context mockContext = Mockito.mock(Context.class);

        DummyRollingPolicy policy = new DummyRollingPolicy();
        policy.setContext(mockContext);

        // Helper to read the protected field 'compressionMode'
        Field compressionModeField = RollingPolicyBase.class.getDeclaredField("compressionMode");
        compressionModeField.setAccessible(true);

        // 1. Pattern ending with .gz → GZIP compression
        policy.setFileNamePattern(new FileNamePattern("mylog-%d{yyyy-MM-dd}.gz", mockContext));
        policy.determineCompressionMode();
        CompressionMode modeGz = (CompressionMode) compressionModeField.get(policy);
        assertEquals("Pattern ending with .gz should select GZ compression", CompressionMode.GZ, modeGz);

        // 2. Pattern ending with .zip → ZIP compression
        policy.setFileNamePattern(new FileNamePattern("mylog-%d{yyyy-MM-dd}.zip", mockContext));
        policy.determineCompressionMode();
        CompressionMode modeZip = (CompressionMode) compressionModeField.get(policy);
        assertEquals("Pattern ending with .zip should select ZIP compression", CompressionMode.ZIP, modeZip);

        // 3. Pattern without compression suffix → no compression
        policy.setFileNamePattern(new FileNamePattern("mylog-%d{yyyy-MM-dd}.log", mockContext));
        policy.determineCompressionMode();
        CompressionMode modeNone = (CompressionMode) compressionModeField.get(policy);
        assertEquals("Pattern without .gz or .zip should select NONE compression", CompressionMode.NONE, modeNone);
    }
}
