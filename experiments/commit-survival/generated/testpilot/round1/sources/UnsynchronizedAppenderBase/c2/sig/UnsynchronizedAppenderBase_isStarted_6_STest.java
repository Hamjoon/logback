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
                // No operation needed for this test
            }
        };

        // Before start() the appender must report not started
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // After start() the appender must report started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // After stop() the appender must report not started again
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
