package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#determineCompressionMode()}.
 */
public class RollingPolicyBase_determineCompressionMode_1_SDTest {

    /**
     * Verifies that the compression mode is correctly derived from the
     * {@link FileNamePattern} suffix:
     * <ul>
     *   <li>".gz"  → {@link CompressionMode#GZIP}</li>
     *   <li>".zip" → {@link CompressionMode#ZIP}</li>
     *   <li>no suffix → {@link CompressionMode#NONE}</li>
     * </ul>
     */
    @Test
    public void testDetermineCompressionMode() {
        // Mock a Logback Context – required by FileNamePattern constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Helper subclass exposing the protected method and state.
        class TestRollingPolicy extends RollingPolicyBase {
            void setPattern(String pattern) {
                this.fileNamePattern = new FileNamePattern(pattern, mockContext);
            }
            CompressionMode invokeDetermineCompressionMode() {
                super.determineCompressionMode();
                return this.compressionMode;
            }
        }

        TestRollingPolicy policy = new TestRollingPolicy();

        // 1. .gz suffix → GZIP
        policy.setPattern("logs/app-%d{yyyy-MM-dd}.gz");
        assertEquals("Expected GZIP compression for .gz suffix",
                CompressionMode.GZIP, policy.invokeDetermineCompressionMode());

        // 2. .zip suffix → ZIP
        policy.setPattern("logs/app-%d{yyyy-MM-dd}.zip");
        assertEquals("Expected ZIP compression for .zip suffix",
                CompressionMode.ZIP, policy.invokeDetermineCompressionMode());

        // 3. No compression suffix → NONE
        policy.setPattern("logs/app-%d{yyyy-MM-dd}.log");
        assertEquals("Expected NO compression when no suffix is present",
                CompressionMode.NONE, policy.invokeDetermineCompressionMode());
    }
}
