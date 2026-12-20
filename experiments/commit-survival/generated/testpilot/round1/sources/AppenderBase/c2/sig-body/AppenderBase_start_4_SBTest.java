package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_start_4_SBTest {

    @Test
    public void testStart() {
        // Create a concrete AppenderBase instance via an anonymous subclass
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op implementation for testing
            }
        };

        // Initially the appender must not be started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Invoke the method under test
        appender.start();

        // After start() the appender must report that it is started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Re‑invoking start() should leave it in the started state without error
        appender.start();
        assertTrue("Appender should remain started after a second start()", appender.isStarted());
    }
}
