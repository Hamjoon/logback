package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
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
import static org.mockito.Mockito.*;

public class RollingFileAppender_rollover_5_SDTest {

    @Test
    public void testRollover() {
        // Create the appender under test
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Mock the RollingPolicy and TriggeringPolicy
        RollingPolicy mockRollingPolicy = mock(RollingPolicy.class);
        TriggeringPolicy mockTriggeringPolicy = mock(TriggeringPolicy.class);

        // Stub the start() methods to avoid side‑effects
        doNothing().when(mockRollingPolicy).start();
        doNothing().when(mockTriggeringPolicy).start();

        // Configure the appender
        Context context = ContextUtil.getContext();
        appender.setContext(context);
        appender.setFile("target/test.log");          // a dummy file name
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // Start the appender – this will also start the mocked policies
        appender.start();

        // Ensure the appender is started and the policies are attached
        assertTrue(appender.isStarted());
        assertSame(mockRollingPolicy, appender.getRollingPolicy());
        assertSame(mockTriggeringPolicy, appender.getTriggeringPolicy());

        // Invoke the method under test
        appender.rollover();

        // Verify that the rolling policy's rollover method was called exactly once
        verify(mockRollingPolicy, times(1)).rollover();

        // No further interactions should have happened with the rolling policy
        verifyNoMoreInteractions(mockRollingPolicy);
    }
}
