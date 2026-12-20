package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_stop_5_SBTest {

    @Test
    public void testStop() {
        // Create a concrete AppenderBase instance with a no‑op append implementation
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no operation needed for this test
            }
        };

        // Initially the appender should not be started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Start the appender and verify it reports as started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Stop the appender and verify it reports as stopped
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
