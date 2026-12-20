package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_start_4_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op implementation for testing
            }
        };

        // Before start() the appender must not be started
        assertFalse("Appender should not be started before start() is called", appender.isStarted());

        // Invoke the method under test
        appender.start();

        // After start() the appender must report as started
        assertTrue("Appender should be started after start() is called", appender.isStarted());
    }
}
