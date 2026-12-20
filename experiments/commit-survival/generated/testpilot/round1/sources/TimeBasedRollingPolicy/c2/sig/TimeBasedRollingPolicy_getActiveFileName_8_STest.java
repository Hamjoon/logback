package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getActiveFileName_8_STest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a policy with a simple date‑based pattern
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        // pattern uses the same date format that TimeBasedRollingPolicy expects
        String pattern = "target/test-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        // Act: start the policy (initialises internal date handling)
        policy.start();

        // Compute the expected active file name using the same date format
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String expectedActiveFileName = "target/test-" + today + ".log";

        // Assert: the policy returns the correct active file name
        assertEquals("Active file name should match the pattern for today",
                expectedActiveFileName, policy.getActiveFileName());

        // Clean up
        policy.stop();
    }
}
