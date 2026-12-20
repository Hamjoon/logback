package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_stop_5_STest {

    /**
     * A minimal concrete AppenderBase implementation that records calls to the
     * protected lifecycle hooks.
     */
    private static class RecordingAppender extends AppenderBase<Object> {
        boolean startInternalCalled = false;
        int stopInternalCallCount = 0;

        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log anything in this test.
        }

        @Override
        protected void startInternal() {
            startInternalCalled = true;
        }

        @Override
        protected void stopInternal() {
            stopInternalCallCount++;
        }
    }

    @Test
    public void testStop() {
        RecordingAppender appender = new RecordingAppender();

        // 1. stop() before start() – should be a no‑op and not invoke stopInternal().
        assertFalse("Appender should not be started initially", appender.isStarted());
        appender.stop();
        assertEquals("stopInternal must not be called when appender was never started",
                0, appender.stopInternalCallCount);

        // 2. start() – triggers startInternal().
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());
        assertTrue("startInternal should have been called", appender.startInternalCalled);

        // 3. stop() after start() – should set started flag to false and invoke stopInternal().
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        assertEquals("stopInternal should have been called exactly once", 1, appender.stopInternalCallCount);

        // 4. stop() again – should be a no‑op and not increase the call count.
        appender.stop();
        assertEquals("stopInternal must not be called again when already stopped",
                1, appender.stopInternalCallCount);
    }
}
