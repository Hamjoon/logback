package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_STest {

    @Test
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() {
        // Create a TimeBasedRollingPolicy instance for a generic Object type
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();

        // Minimal required configuration
        rollingPolicy.setContext(new ContextBase());
        rollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Start the policy so that internal components (including the naming/triggering policy) are created
        rollingPolicy.start();

        // Verify that the policy started correctly
        assertTrue("Rolling policy should be started", rollingPolicy.isStarted());

        // Retrieve the TimeBasedFileNamingAndTriggeringPolicy
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy =
                rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();

        // The naming/triggering policy must not be null after start()
        assertNotNull("TimeBasedFileNamingAndTriggeringPolicy should not be null after start()", namingPolicy);

        // The file name pattern stored inside the naming policy must match the one we set
        assertEquals("File name pattern should be propagated to the naming policy",
                "test-%d{yyyy-MM-dd}.log",
                namingPolicy.getFileNamePattern().toString());

        // Clean up
        rollingPolicy.stop();
    }
}
