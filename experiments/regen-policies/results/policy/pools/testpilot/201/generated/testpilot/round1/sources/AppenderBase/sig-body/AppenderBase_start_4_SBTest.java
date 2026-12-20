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
                // no‑op for testing
            }
        };

        // Before start the appender must not be marked as started
        assertFalse("Appender should not be started initially", appender.isStarted());

        // Invoke start()
        appender.start();

        // After start the appender must be marked as started
        assertTrue("Appender should be started after calling start()", appender.isStarted());

        // Calling start() a second time must leave the state unchanged (still started)
        appender.start();
        assertTrue("Appender should remain started after a second start()", appender.isStarted());
    }
}
