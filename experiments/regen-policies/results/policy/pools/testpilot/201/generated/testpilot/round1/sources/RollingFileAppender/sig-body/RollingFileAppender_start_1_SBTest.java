package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a spy so we can verify protected calls like addWarn(...)
        RollingFileAppender<Object> appender = spy(new RollingFileAppender<>());

        // Give the appender a name (used in the warning message)
        appender.setName("testAppender");

        // Do NOT set a TriggeringPolicy – this should cause start() to abort early
        appender.start();

        // Verify that a warning about the missing TriggeringPolicy was issued
        verify(appender).addWarn(contains("No TriggeringPolicy"));

        // The appender must not be marked as started
        assertFalse("Appender should not be started when TriggeringPolicy is missing", appender.isStarted());
    }
}
