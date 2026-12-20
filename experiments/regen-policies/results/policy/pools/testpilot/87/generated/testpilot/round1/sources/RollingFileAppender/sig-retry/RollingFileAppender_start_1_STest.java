package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingFileAppender#start()} method.
 */
public class RollingFileAppender_start_1_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testStart() {
        // Obtain a real Context (required by many Logback components)
        Context context = new ContextBase();

        // Create the appender under test
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setFile("target/rollingFileAppender_start_test.log");

        // Prepare a mock RollingPolicy
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockRollingPolicy);

        // Prepare a mock TriggeringPolicy
        TriggeringPolicy<Object> mockTriggeringPolicy =
                (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // Set a valid file name pattern – otherwise start() would abort with an error.
        appender.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // -----------------------------------------------------------------
        // Exercise the method under test
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Verify interactions and state
        // -----------------------------------------------------------------
        // Both policies should have been started.
        Mockito.verify(mockRollingPolicy).start();
        Mockito.verify(mockTriggeringPolicy).start();

        // The appender itself must be marked as started.
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // Clean up
        appender.stop();
    }
}
