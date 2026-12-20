package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class RollingPolicyBase_setFileNamePattern_2_STest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and exercise {@code setFileNamePattern(String)}.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        public void rollover() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testSetFileNamePattern() {
        // Arrange – create a dummy policy and give it a mocked Context
        DummyRollingPolicy policy = new DummyRollingPolicy();
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Act – set a pattern that includes a gzip suffix
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.gz";
        policy.setFileNamePattern(pattern);

        // Assert – the internal pattern string must be stored correctly
        String storedPattern = policy.getFileNamePattern(); // returns the pattern string
        assertNotNull("FileNamePattern should not be null after setting a non‑null pattern", storedPattern);
        assertEquals("Stored pattern string must match the supplied one", pattern, storedPattern);

        // The compression mode derived from the pattern must be GZIP (or GZ depending on the enum version)
        // The enum in this code base uses the constant GZ for gzip compression.
        assertEquals("Compression mode should be GZ for a .gz suffix",
                CompressionMode.GZ, policy.getCompressionMode());

        // Act – set the pattern to null and verify the reset behaviour
        policy.setFileNamePattern(null);

        // Assert – both the pattern string and compression mode must be cleared / reset
        assertNull("FileNamePattern should be null after setting a null pattern", policy.getFileNamePattern());
        assertEquals("Compression mode should revert to NONE after null pattern",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
