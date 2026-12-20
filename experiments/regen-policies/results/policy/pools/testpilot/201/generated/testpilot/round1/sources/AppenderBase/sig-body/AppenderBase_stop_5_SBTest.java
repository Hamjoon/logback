package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_stop_5_SBTest {

    @Test
    public void testStop() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No-op for testing
            }
        };

        // Initially the appender should not be started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Start the appender and verify it is started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop() and verify the started flag is cleared
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // Calling stop() again must leave the appender in the stopped state without error
        appender.stop();
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }
}
