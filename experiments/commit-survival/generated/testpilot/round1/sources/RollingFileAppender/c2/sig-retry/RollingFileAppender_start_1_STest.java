package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.rolling.RollingPolicy;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingFileAppender#start()} method.
 */
public class RollingFileAppender_start_1_STest {

    @Test
    public void testStart() {
        // Create the appender and configure the minimal required properties.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a concrete Context instance (ContextUtil.getContext() is not static).
        appender.setContext(new ContextBase());

        // The file to which the appender would write (no actual I/O is performed in this test).
        appender.setFile("target/rolling-test.log");

        // A valid file name pattern is required for the appender to start.
        // The RollingFileAppender API expects a FileNamePattern object, not a raw String.
        appender.setFileNamePattern(new FileNamePattern("target/rolling-test-%d{yyyy-MM-dd}.log", null));

        // Mock the RollingPolicy and TriggeringPolicy to verify that start() delegates to them.
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        TriggeringPolicy mockTriggeringPolicy = Mockito.mock(TriggeringPolicy.class);

        // Attach the mocks to the appender.
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // Invoke start().
        appender.start();

        // The appender should report that it has started.
        assertTrue("Appender should be started", appender.isStarted());

        // Verify that the policies' start() methods were called exactly once.
        Mockito.verify(mockRollingPolicy, Mockito.times(1)).start();
        Mockito.verify(mockTriggeringPolicy, Mockito.times(1)).start();

        // Clean up – stop the appender to avoid side‑effects for other tests.
        appender.stop();
    }
}
