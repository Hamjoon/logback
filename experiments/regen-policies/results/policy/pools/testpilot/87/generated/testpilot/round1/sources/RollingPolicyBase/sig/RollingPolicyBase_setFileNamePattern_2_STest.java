package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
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

        // Assert – the internal FileNamePattern must be created correctly
        FileNamePattern fnp = policy.getFileNamePattern();
        assertNotNull("FileNamePattern should not be null after setting a non‑null pattern", fnp);
        assertEquals("Stored pattern string must match the supplied one", pattern, fnp.getPattern());

        // The compression mode derived from the pattern must be GZIP
        assertEquals("Compression mode should be GZIP for a .gz suffix",
                CompressionMode.GZIP, policy.getCompressionMode());

        // Act – set the pattern to null and verify the reset behaviour
        policy.setFileNamePattern(null);

        // Assert – both the FileNamePattern and compression mode must be cleared
        assertNull("FileNamePattern should be null after setting a null pattern", policy.getFileNamePattern());
        assertEquals("Compression mode should revert to NONE after null pattern",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
