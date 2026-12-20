package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link DefaultShutdownHook#run()} method.
 */
public class DefaultShutdownHook_run_3_SBTest {

    /**
     * Verifies that {@code run()} respects a non‑zero delay, logs the expected
     * message and finally invokes {@code stop()} on the hook.
     */
    @Test
    public void testRun() {
        // Create a concrete subclass that records calls to addInfo and stop()
        class RecordingShutdownHook extends DefaultShutdownHook {
            boolean stopped = false;
            String loggedInfo = null;

            @Override
            protected void addInfo(String msg) {
                // capture the info message instead of sending it to the real logger
                this.loggedInfo = msg;
            }

            @Override
            public void stop() {
                // record that stop() was invoked
                this.stopped = true;
                super.stop(); // keep the original behaviour (if any)
            }
        }

        RecordingShutdownHook hook = new RecordingShutdownHook();

        // Use a tiny positive delay so the sleep branch is exercised without
        // causing a noticeable pause in the test execution.
        hook.setDelay(Duration.buildByMilliseconds(5));

        // Execute the method under test
        hook.run();

        // Verify that the hook logged the sleeping message
        assertNotNull("addInfo should have been called", hook.loggedInfo);
        assertThat("Info message should contain the delay description",
                hook.loggedInfo, Matchers.containsString("Sleeping for"));

        // Verify that stop() was eventually called
        assertTrue("stop() should have been invoked by run()", hook.stopped);
    }
}
