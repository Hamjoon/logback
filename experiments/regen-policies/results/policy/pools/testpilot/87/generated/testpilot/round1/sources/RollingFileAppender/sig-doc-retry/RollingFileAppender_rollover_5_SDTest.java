package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.File;

/**
 * Test for {@link RollingFileAppender#rollover()}.
 * The test verifies that the appender delegates the rollover operation
 * to its {@link RollingPolicy}.
 */
public class RollingFileAppender_rollover_5_SDTest {

    @Test
    public void testRollover() throws Exception {
        // Create a temporary file to act as the active log file.
        File tempLogFile = File.createTempFile("logback-test", ".log");
        tempLogFile.deleteOnExit();

        // Mock a Context – the real implementation is not needed for this test.
        Context mockContext = Mockito.mock(Context.class);

        // Instantiate the appender and configure the minimal required state.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(mockContext);
        appender.setFile(tempLogFile.getAbsolutePath());

        // Mock a RollingPolicy that records the rollover call.
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        // The appender will call these methods during start(); stub them to no‑op.
        Mockito.doNothing().when(mockPolicy).setParent(appender);
        Mockito.doNothing().when(mockPolicy).setContext(Mockito.any(Context.class));
        Mockito.doReturn(true).when(mockPolicy).isStarted();
        Mockito.doNothing().when(mockPolicy).start();
        Mockito.doNothing().when(mockPolicy).stop();
        // The method we actually want to verify.
        Mockito.doNothing().when(mockPolicy).rollover();

        // Wire the mock policy into the appender.
        appender.setRollingPolicy(mockPolicy);

        // A triggering policy is required for start() but its behaviour is irrelevant here.
        TriggeringPolicy<Object> mockTrigger = Mockito.mock(TriggeringPolicy.class);
        Mockito.doNothing().when(mockTrigger).start();
        Mockito.doNothing().when(mockTrigger).stop();
        appender.setTriggeringPolicy(mockTrigger);

        // Start the appender – this will also start the mocked policies.
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Invoke the method under test.
        appender.rollover();

        // Verify that the rollover was delegated exactly once to the policy.
        Mockito.verify(mockPolicy, Mockito.times(1)).rollover();
    }
}
