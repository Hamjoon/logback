package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link RollingFileAppender#stop()} method.
 */
public class RollingFileAppender_stop_2_STest {

    @Test
    public void testStop() throws IOException {
        // Create a temporary file so that the appender can be started without touching the real filesystem.
        File tempFile = File.createTempFile("rollingFileAppenderTest", ".log");
        tempFile.deleteOnExit();

        // Create the appender instance.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Mock the RollingPolicy and TriggeringPolicy.
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        TriggeringPolicy<Object> mockTriggeringPolicy = Mockito.mock(TriggeringPolicy.class);

        // Wire the mocks into the appender.
        // ContextUtil.getContext() is not static in this version of Logback, so we create a Context manually.
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // Start the appender – this should start the policies as well.
        appender.start();

        // Ensure the appender reports as started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Reset interactions so we can verify only the stop() calls.
        Mockito.reset(mockRollingPolicy, mockTriggeringPolicy);

        // Invoke the method under test.
        appender.stop();

        // Verify that the policies' stop() methods were called exactly once.
        Mockito.verify(mockRollingPolicy, Mockito.times(1)).stop();
        Mockito.verify(mockTriggeringPolicy, Mockito.times(1)).stop();

        // The appender itself should no longer be started.
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
