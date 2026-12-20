package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_start_4_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete subclass of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op implementation for testing
            }
        };

        // Before start the appender must not be marked as started
        assertFalse("Appender should not be started before start() is called", appender.isStarted());

        // Invoke the method under test
        appender.start();

        // After start the internal 'started' flag must be true
        assertTrue("Appender should be started after start() is called", appender.isStarted());
    }
}
