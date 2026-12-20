package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_isStarted_6_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Initially the appender must not be started
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // After calling start(), isStarted() must return true
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // After calling stop(), isStarted() must return false again
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
