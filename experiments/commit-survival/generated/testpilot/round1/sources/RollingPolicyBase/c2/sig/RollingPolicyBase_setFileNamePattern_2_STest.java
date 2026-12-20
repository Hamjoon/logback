package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#setFileNamePattern(String)}.
 */
public class RollingPolicyBase_setFileNamePattern_2_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and inspect its protected state.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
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

        // expose protected fields for verification
        FileNamePattern getFileNamePattern() {
            return this.fileNamePattern;
        }

        CompressionMode getCompressionMode() {
            return this.compressionMode;
        }
    }

    @Test
    public void testSetFileNamePattern() {
        // Arrange: create a dummy policy and a mock context
        Context mockContext = Mockito.mock(Context.class);
        DummyRollingPolicy policy = new DummyRollingPolicy();
        policy.setContext(mockContext);

        // Act 1: set a pattern that includes gzip compression
        String gzPattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        policy.setFileNamePattern(gzPattern);

        // Assert 1: the internal FileNamePattern stores the exact pattern string
        assertNotNull("fileNamePattern should not be null after setting", policy.getFileNamePattern());
        assertEquals("Pattern string should be stored unchanged", gzPattern,
                policy.getFileNamePattern().getPattern());

        // Assert 2: compression mode should be detected as GZ
        assertEquals("Compression mode should be GZ for .gz suffix",
                CompressionMode.GZ, policy.getCompressionMode());

        // Act 2: set a pattern without any compression suffix
        String plainPattern = "logs/app-%d{yyyy-MM-dd}.%i.log";
        policy.setFileNamePattern(plainPattern);

        // Assert 3: pattern string updates correctly
        assertEquals("Pattern string should be updated to the new value", plainPattern,
                policy.getFileNamePattern().getPattern());

        // Assert 4: compression mode should be NONE when no suffix is present
        assertEquals("Compression mode should be NONE when no compression suffix is present",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
