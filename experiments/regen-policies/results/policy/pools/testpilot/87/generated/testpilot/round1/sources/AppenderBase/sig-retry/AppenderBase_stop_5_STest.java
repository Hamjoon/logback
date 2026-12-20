package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_stop_5_STest {

    // Concrete Appender used only for testing the stop() behaviour.
    private static class TestAppender extends AppenderBase<Object> {
        int stopAppenderCalls = 0;

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        protected void startAppender() {
            // no‑op – we only need the started flag to be set
        }

        @Override
        protected void stopAppender() {
            stopAppenderCalls++;
        }
    }

    @Test
    public void testStop() {
        TestAppender appender = new TestAppender();

        // initially not started
        assertFalse(appender.isStarted());

        // start the appender – this should set the started flag
        appender.start();
        assertTrue(appender.isStarted());

        // first stop – should clear the flag and invoke stopAppender once
        appender.stop();
        assertFalse(appender.isStarted());
        assertEquals(1, appender.stopAppenderCalls);

        // second stop – should be a no‑op (stopAppender must not be called again)
        appender.stop();
        assertEquals(1, appender.stopAppenderCalls);
    }
}
