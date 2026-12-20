package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_stop_5_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of UnsynchronizedAppenderBase using an anonymous subclass
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }
        };

        // Initially the appender must not be started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Start the appender and verify the state
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop() – the method under test
        appender.stop();

        // After stop() the started flag must be false
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // Re‑invoking stop() must leave the state unchanged and must not throw
        appender.stop();
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }
}
