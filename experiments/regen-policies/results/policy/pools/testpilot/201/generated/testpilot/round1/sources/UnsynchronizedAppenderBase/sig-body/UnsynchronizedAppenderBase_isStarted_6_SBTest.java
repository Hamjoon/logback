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

        // Initially the appender should not be started
        assertFalse("Appender should be not started before start()", appender.isStarted());

        // After calling start(), it should report as started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // After calling stop(), it should report as not started again
        appender.stop();
        assertFalse("Appender should be not started after stop()", appender.isStarted());
    }
}
