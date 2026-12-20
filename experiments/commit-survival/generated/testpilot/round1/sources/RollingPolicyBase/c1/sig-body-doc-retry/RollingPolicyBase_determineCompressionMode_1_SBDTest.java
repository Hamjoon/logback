package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link RollingPolicyBase#determineCompressionMode()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code DummyRollingPolicy} did not implement the abstract methods required by {@link RollingPolicyBase}.</li>
 *   <li>{@code setFileNamePattern} expects a {@code String}, not a {@code FileNamePattern} instance.</li>
 * </ul>
 * This version fixes both problems while keeping the original package and class name.
 */
public class RollingPolicyBase_determineCompressionMode_1_SBDTest {

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} that implements the
     * abstract methods with dummy behaviour. This allows us to invoke the
     * protected {@code determineCompressionMode()} method for testing.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() {
            // No‑op – not needed for this test
        }

        // -----------------------------------------------------------------
        // Abstract methods required by RollingPolicyBase – they are not used
        // in this test, so we provide simple stub implementations.
        // -----------------------------------------------------------------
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
    }

    @Test
    public void testDetermineCompressionMode() throws Exception {
        // Mock Logback context – required by RollingPolicyBase
        Context mockContext = Mockito.mock(Context.class);

        DummyRollingPolicy policy = new DummyRollingPolicy();
        policy.setContext(mockContext);

        // Access the protected field 'compressionMode' to verify the result
        Field compressionModeField = RollingPolicyBase.class.getDeclaredField("compressionMode");
        compressionModeField.setAccessible(true);

        // 1. Pattern ending with .gz → GZIP compression
        policy.setFileNamePattern("mylog-%d{yyyy-MM-dd}.gz");
        policy.determineCompressionMode();
        CompressionMode modeGz = (CompressionMode) compressionModeField.get(policy);
        assertEquals("Pattern ending with .gz should select GZ compression",
                CompressionMode.GZ, modeGz);

        // 2. Pattern ending with .zip → ZIP compression
        policy.setFileNamePattern("mylog-%d{yyyy-MM-dd}.zip");
        policy.determineCompressionMode();
        CompressionMode modeZip = (CompressionMode) compressionModeField.get(policy);
        assertEquals("Pattern ending with .zip should select ZIP compression",
                CompressionMode.ZIP, modeZip);

        // 3. Pattern without compression suffix → no compression
        policy.setFileNamePattern("mylog-%d{yyyy-MM-dd}.log");
        policy.determineCompressionMode();
        CompressionMode modeNone = (CompressionMode) compressionModeField.get(policy);
        assertEquals("Pattern without .gz or .zip should select NONE compression",
                CompressionMode.NONE, modeNone);
    }
}
