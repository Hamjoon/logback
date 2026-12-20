package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_STest {

    @Test
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() {
        // Arrange – create a TimeBasedRollingPolicy and configure the minimal required properties
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(new ContextBase());
        // A simple daily pattern; the actual pattern syntax is not important for this test
        rollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // Act – start the policy (this triggers creation of the internal naming/triggering policy)
        rollingPolicy.start();

        // Assert – the policy must be started and the internal naming/triggering policy must be non‑null
        assertTrue("RollingPolicy should be started", rollingPolicy.isStarted());

        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy =
                rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();

        assertNotNull("TimeBasedFileNamingAndTriggeringPolicy should not be null after start()", namingPolicy);
        // Verify that the naming policy received the same file name pattern we supplied
        assertEquals("File name pattern should be propagated to the naming policy",
                "test-%d{yyyy-MM-dd}.log", namingPolicy.getFileNamePattern());
    }
}
