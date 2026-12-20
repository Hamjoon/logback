package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_stop_5_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Initially the appender should not be started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Start the appender and verify the state
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop() and verify that the started flag is cleared
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // Calling stop() again must leave the appender in the stopped state without error
        appender.stop();
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }
}
