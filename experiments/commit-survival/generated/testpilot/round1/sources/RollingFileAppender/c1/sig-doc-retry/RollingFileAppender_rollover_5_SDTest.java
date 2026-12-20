package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test that {@link RollingFileAppender#rollover()} correctly delegates to the
 * configured {@link RollingPolicy}.
 */
public class RollingFileAppender_rollover_5_SDTest {

    @Test
    public void testRollover() {
        // Create the appender under test
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a minimal context required by the appender.
        // In newer Logback versions ContextUtil no longer exposes getContextBase(),
        // so we instantiate a ContextBase directly.
        appender.setContext(new ContextBase());

        // Mock the RollingPolicy and TriggeringPolicy
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        TriggeringPolicy<Object> mockTriggeringPolicy = Mockito.mock(TriggeringPolicy.class);

        // Wire the mocks into the appender
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // A file name is required for the appender to start successfully
        appender.setFile("target/test.log");

        // Start the appender (this will also start the mocked policies)
        appender.start();

        // Invoke the method under test
        appender.rollover();

        // Verify that the rolling policy's rollover method was called exactly once
        Mockito.verify(mockRollingPolicy, Mockito.times(1)).rollover();
    }
}
