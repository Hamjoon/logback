package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_isStarted_6_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }
        };

        // 1. Before start() the appender must not be started
        assertFalse("Appender should be not started initially", appender.isStarted());

        // 2. After start() the appender must report started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // 3. Calling start() again must keep the started state unchanged
        appender.start();
        assertTrue("Appender should remain started after a second start()", appender.isStarted());

        // 4. After stop() the appender must report not started
        appender.stop();
        assertFalse("Appender should be not started after stop()", appender.isStarted());

        // 5. Calling stop() again must keep the not‑started state unchanged
        appender.stop();
        assertFalse("Appender should remain not started after a second stop()", appender.isStarted());
    }
}
