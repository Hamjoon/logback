package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_start_4_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // Before start() the appender must not be started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Invoke the method under test
        appender.start();

        // After start() the started flag must be true
        assertTrue("Appender should be started after start()", appender.isStarted());
    }
}
