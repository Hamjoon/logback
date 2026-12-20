package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // Arrange: create a policy with a valid file name pattern that includes compression
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        // pattern ending with .gz should trigger GZ compression mode
        String pattern = "test-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(pattern);

        // Act: start the policy
        policy.start();

        // Assert: the policy should be started
        assertTrue("Policy should be started", policy.isStarted());

        // Assert: the compression mode should be detected as GZ
        assertEquals("Compression mode should be GZ for .gz suffix",
                CompressionMode.GZ, policy.getCompressionMode());

        // Assert: the internal FileNamePattern should reflect the supplied pattern
        assertNotNull("FileNamePattern should not be null after start", policy.getFileNamePattern());
        // getFileNamePattern() returns a String, so compare directly
        assertEquals("FileNamePattern should match the supplied pattern",
                pattern, policy.getFileNamePattern());

        // Clean up
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }
}
