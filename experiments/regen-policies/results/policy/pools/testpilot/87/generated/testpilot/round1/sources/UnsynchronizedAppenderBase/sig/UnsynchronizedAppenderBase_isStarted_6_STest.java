package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_isStarted_6_STest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Before start the appender must not be started
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // After invoking start() the appender should report as started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // After invoking stop() the appender should no longer be started
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
