package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingFileAppender#stop()} method.
 */
public class RollingFileAppender_stop_2_STest {

    @Test
    public void testStop() {
        // Create the appender under test
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Minimal required configuration
        appender.setContext(ContextUtil.getContext());
        appender.setName("TEST-APPENDER");
        appender.setFile("target/rollingfileappender_stop_test.log");

        // Mock RollingPolicy and TriggeringPolicy
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        TriggeringPolicy mockTriggeringPolicy = Mockito.mock(TriggeringPolicy.class);

        // Stub lifecycle methods so that start/stop do not throw
        Mockito.doNothing().when(mockRollingPolicy).start();
        Mockito.doNothing().when(mockRollingPolicy).stop();
        Mockito.doNothing().when(mockTriggeringPolicy).start();
        // TriggeringPolicy does not define stop() in older versions, but mock it defensively
        Mockito.doNothing().when(mockTriggeringPolicy).stop();

        // Wire the mocks into the appender
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // Start the appender – this should start the policies as well
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Now invoke stop()
        appender.stop();

        // Verify that the rolling policy's stop() was called exactly once
        Mockito.verify(mockRollingPolicy, Mockito.times(1)).stop();

        // Verify that the triggering policy's stop() (if any) was called
        Mockito.verify(mockTriggeringPolicy, Mockito.times(1)).stop();

        // The appender itself must report that it is no longer started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // Additionally, the underlying file should be closed – we can check that the
        // FileAppender's output stream is null after stop()
        assertNull("Output stream should be null after stop()", appender.getOutputStream());
    }
}
