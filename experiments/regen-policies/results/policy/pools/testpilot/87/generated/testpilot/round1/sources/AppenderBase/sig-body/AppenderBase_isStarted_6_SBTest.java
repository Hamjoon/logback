package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_isStarted_6_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete AppenderBase instance via an anonymous subclass
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Initially the appender should not be started
        assertFalse("Appender should be not started before start()", appender.isStarted());

        // Provide a context to avoid warnings during start()
        appender.setContext(new ContextBase());

        // Start the appender and verify the state
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Stop the appender and verify the state again
        appender.stop();
        assertFalse("Appender should be not started after stop()", appender.isStarted());
    }
}
