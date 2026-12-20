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
                // no‑op for testing
            }
        };

        // Initially the appender is not started
        assertFalse("Appender should not be started initially", appender.isStarted());

        // Calling stop() when not started must leave the state unchanged (still not started)
        appender.stop();
        assertFalse("Appender should remain not started after stop() when it was never started", appender.isStarted());

        // Start the appender and verify the state
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Stop the appender and verify that the started flag is cleared
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
