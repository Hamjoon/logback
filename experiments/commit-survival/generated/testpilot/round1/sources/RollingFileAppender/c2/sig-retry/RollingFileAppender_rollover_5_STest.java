package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.ContextBase;               // <-- added
import ch.qos.logback.core.rolling.RollingPolicy;    // <-- added
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#rollover()}.
 * The test verifies that the appender delegates the rollover operation
 * to the configured {@link RollingPolicy}.
 */
public class RollingFileAppender_rollover_5_STest {

    @Test
    public void testRollover() {
        // Create a RollingFileAppender instance (type parameter is irrelevant for the test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a Logback context – required for proper start/stop handling
        appender.setContext(new ContextBase());   // <-- fixed

        // Mock a RollingPolicy and inject it into the appender
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockPolicy);

        // Start the appender so that internal state (e.g., isStarted) is consistent
        appender.start();

        // Ensure the appender reports as started before invoking rollover
        assertTrue("Appender should be started", appender.isStarted());

        // Invoke the method under test
        appender.rollover();

        // Verify that the appender delegated the call to the RollingPolicy exactly once
        Mockito.verify(mockPolicy, Mockito.times(1)).rollover();
    }
}
