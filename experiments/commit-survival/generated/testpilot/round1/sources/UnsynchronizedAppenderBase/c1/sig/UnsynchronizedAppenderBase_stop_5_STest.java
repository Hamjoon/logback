package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_stop_5_STest {

    // A minimal concrete appender to expose the protected lifecycle hooks.
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        boolean startInternalCalled = false;
        boolean stopInternalCalled = false;

        @Override
        protected void append(Object eventObject) {
            // No‑op: this appender does not actually write anything.
        }

        @Override
        protected void startInternal() {
            startInternalCalled = true;
        }

        @Override
        protected void stopInternal() {
            stopInternalCalled = true;
        }
    }

    @Test
    public void testStop() {
        TestAppender appender = new TestAppender();

        // Initially the appender is not started.
        assertFalse("Appender should be stopped initially", appender.isStarted());

        // Start the appender and verify the start hook was invoked.
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());
        assertTrue("startInternal() should have been called", appender.startInternalCalled);
        assertFalse("stopInternal() must not have been called yet", appender.stopInternalCalled);

        // Reset the flag to ensure stopInternal() is called exactly once.
        appender.stopInternalCalled = false;

        // Stop the appender and verify the stop hook was invoked and the state changed.
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
        assertTrue("stopInternal() should have been called", appender.stopInternalCalled);
    }
}
