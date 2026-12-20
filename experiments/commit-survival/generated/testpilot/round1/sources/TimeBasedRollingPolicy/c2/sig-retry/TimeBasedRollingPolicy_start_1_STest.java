package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link TimeBasedRollingPolicy#start()} method.
 */
public class TimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // Arrange – create a minimal Logback context and a mock parent appender
        ContextBase context = new ContextBase();
        RollingFileAppender<?> parent = Mockito.mock(RollingFileAppender.class);
        Mockito.when(parent.getContext()).thenReturn(context);

        // Create the policy and configure the mandatory properties
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(context);
        policy.setParent(parent);
        // Use a pattern that contains a date token and a gzip suffix – this should
        // trigger the GZ compression mode.
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(pattern);

        // Act – start the policy
        policy.start();

        // Assert – the policy should be started
        assertTrue("Policy should be started after a successful start()", policy.isStarted());

        // The compression mode must be GZ because the pattern ends with ".gz"
        assertEquals("Compression mode should be GZ for pattern ending with .gz",
                CompressionMode.GZ, policy.getCompressionMode());

        // The internal FileNamePattern string should reflect the supplied pattern
        String fileNamePattern = policy.getFileNamePattern(); // returns a String in this version
        assertNotNull("FileNamePattern string should be created", fileNamePattern);
        assertEquals("FileNamePattern string representation must match the supplied pattern",
                pattern, fileNamePattern);

        // The policy should have a non‑null time based file naming and triggering policy
        assertNotNull("TimeBasedFileNamingAndTriggeringPolicy must be instantiated",
                policy.getTimeBasedFileNamingAndTriggeringPolicy());
    }
}
