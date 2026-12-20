package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.Context;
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
    @SuppressWarnings("unchecked")
    public void testStart() {
        // Obtain a real Context (required by many Logback components)
        Context context = ContextUtil.getContext();

        // Create the appender under test
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setFile("target/rollingFileAppender_start_test.log");

        // Prepare a mock RollingPolicy
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        // The RollingPolicy needs a context before start() is called; we let the appender do it.
        appender.setRollingPolicy(mockRollingPolicy);

        // Prepare a mock TriggeringPolicy
        TriggeringPolicy<Object> mockTriggeringPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // Set a valid file name pattern – otherwise start() would abort with an error.
        FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        appender.setFileNamePattern(fnp);

        // -----------------------------------------------------------------
        // Exercise the method under test
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Verify interactions and state
        // -----------------------------------------------------------------
        // Both policies should have been given the same context and started.
        Mockito.verify(mockRollingPolicy).setContext(context);
        Mockito.verify(mockRollingPolicy).start();

        Mockito.verify(mockTriggeringPolicy).setContext(context);
        Mockito.verify(mockTriggeringPolicy).start();

        // The appender itself must be marked as started.
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // Clean up
        appender.stop();
    }
}
