package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_isStarted_6_STest {

    @Test
    public void testIsStarted() {
        // Create a concrete AppenderBase instance with a no‑op append implementation
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no operation needed for this test
            }
        };

        // Initially the appender should not be started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // After calling start(), isStarted() must return true
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // After calling stop(), isStarted() must return false again
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
