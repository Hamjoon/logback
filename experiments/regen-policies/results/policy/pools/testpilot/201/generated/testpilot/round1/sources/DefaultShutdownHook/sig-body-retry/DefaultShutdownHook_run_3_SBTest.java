package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests the behaviour of {@link DefaultShutdownHook#run()}.
 *
 * <p>The test verifies that:
 * <ul>
 *   <li>When the configured {@code delay} is greater than zero the hook logs an
 *       informational message containing the delay description.</li>
 *   <li>The {@code stop()} method of the superclass is always invoked.</li>
 * </ul>
 *
 * <p>Both the positive‑delay and zero‑delay paths are exercised in a single
 * test method as required.</p>
 */
public class DefaultShutdownHook_run_3_SBTest {

    /**
     * A concrete {@link DefaultShutdownHook} that records calls to {@code addInfo}
     * and {@code stop()} so that they can be asserted in the test.
     */
    private static class RecordingShutdownHook extends DefaultShutdownHook {

        boolean addInfoCalled = false;
        String addInfoMessage = null;
        boolean stopCalled = false;

        RecordingShutdownHook(Duration delay) {
            // The real {@code DefaultShutdownHook} expects a {@link Context} and a {@link Duration}.
            // Passing {@code null} for the context is acceptable for this unit test because the
            // implementation does not dereference it when only {@code addInfo}/{@code stop}
            // are overridden.
            super((Context) null, delay);
        }

        @Override
        public void addInfo(String msg) {
            addInfoCalled = true;
            addInfoMessage = msg;
        }

        @Override
        public void stop() {
            stopCalled = true;
        }
    }

    @Test
    public void testRun() {
        // --------------------------------------------------------------
        // 1. Positive delay (10 ms) – the hook should log an info message.
        // --------------------------------------------------------------
        RecordingShutdownHook hookPositive = new RecordingShutdownHook(new Duration(10L));
        hookPositive.run();

        assertTrue("addInfo should have been called for a positive delay", hookPositive.addInfoCalled);
        assertNotNull("addInfo message must not be null", hookPositive.addInfoMessage);
        assertTrue("addInfo message should contain the delay description",
                hookPositive.addInfoMessage.contains("Sleeping for"));
        assertTrue("stop() must have been called", hookPositive.stopCalled);

        // --------------------------------------------------------------
        // 2. Zero delay – no info message should be logged, but stop() must run.
        // --------------------------------------------------------------
        RecordingShutdownHook hookZero = new RecordingShutdownHook(new Duration(0L));
        hookZero.run();

        assertFalse("addInfo must NOT be called when delay is zero", hookZero.addInfoCalled);
        assertTrue("stop() must still be called even when delay is zero", hookZero.stopCalled);
    }
}
