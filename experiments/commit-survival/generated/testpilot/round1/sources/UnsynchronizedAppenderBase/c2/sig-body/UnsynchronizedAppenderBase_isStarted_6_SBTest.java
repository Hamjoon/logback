package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_isStarted_6_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Initially the appender must not be started
        assertFalse("Appender should be not started before start()", appender.isStarted());

        // After invoking start(), the appender should report started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // After invoking stop(), the appender should report not started again
        appender.stop();
        assertFalse("Appender should be not started after stop()", appender.isStarted());
    }
}
