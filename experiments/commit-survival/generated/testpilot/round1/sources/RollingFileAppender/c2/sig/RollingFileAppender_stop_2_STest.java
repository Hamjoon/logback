package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingPolicy;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#stop()}.
 */
public class RollingFileAppender_stop_2_STest {

    @Test
    public void testStop() {
        // Create a RollingFileAppender instance
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Set a simple context
        appender.setContext(new ContextBase());

        // Configure mandatory properties
        appender.setFile("target/test-stop.log");
        appender.setAppend(true);
        appender.setPrudent(false);

        // Mock RollingPolicy and TriggeringPolicy
        @SuppressWarnings("unchecked")
        RollingPolicy<Object> mockRollingPolicy = (RollingPolicy<Object>) Mockito.mock(RollingPolicy.class);
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockTriggeringPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);

        // Wire the mocks into the appender
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // Start the appender – this should also start the mocked policies
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Invoke stop()
        appender.stop();

        // Verify that the appender reports it is no longer started
        assertFalse("Appender should be stopped", appender.isStarted());

        // Verify that the rolling policy and triggering policy were stopped
        Mockito.verify(mockRollingPolicy, Mockito.times(1)).stop();
        Mockito.verify(mockTriggeringPolicy, Mockito.times(1)).stop();

        // The file name should remain unchanged after stop
        assertEquals("target/test-stop.log", appender.getFile());
    }
}
