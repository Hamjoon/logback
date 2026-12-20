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

        // In recent Logback versions the lifecycle hooks are `start()` and `stop()`,
        // not `startInternal()` / `stopInternal()`. We override them and delegate to
        // the superclass to preserve the normal lifecycle behaviour.
        @Override
        public void start() {
            super.start();               // ensure the started flag is set
            startInternalCalled = true; // record that the hook was invoked
        }

        @Override
        public void stop() {
            super.stop();                // ensure the started flag is cleared
            stopInternalCalled = true;  // record that the hook was invoked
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
