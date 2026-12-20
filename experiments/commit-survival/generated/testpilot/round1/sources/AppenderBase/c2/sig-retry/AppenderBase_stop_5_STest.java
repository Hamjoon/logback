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
        boolean startCalled = false;
        int stopCallCount = 0;

        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log anything in this test.
        }

        // In the version of Logback used for the test the lifecycle hooks are
        // named start() and stop() (protected), not startInternal() /
        // stopInternal().
        @Override
        protected void start() {
            startCalled = true;
        }

        @Override
        protected void stop() {
            stopCallCount++;
        }
    }

    @Test
    public void testStop() {
        RecordingAppender appender = new RecordingAppender();

        // 1. stop() before start() – should be a no‑op and not invoke stop().
        assertFalse("Appender should not be started initially", appender.isStarted());
        appender.stop();
        assertEquals("stop must not be called when appender was never started",
                0, appender.stopCallCount);

        // 2. start() – triggers start().
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());
        assertTrue("start should have been called", appender.startCalled);

        // 3. stop() after start() – should set started flag to false and invoke stop().
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        assertEquals("stop should have been called exactly once", 1, appender.stopCallCount);

        // 4. stop() again – should be a no‑op and not increase the call count.
        appender.stop();
        assertEquals("stop must not be called again when already stopped",
                1, appender.stopCallCount);
    }
}
