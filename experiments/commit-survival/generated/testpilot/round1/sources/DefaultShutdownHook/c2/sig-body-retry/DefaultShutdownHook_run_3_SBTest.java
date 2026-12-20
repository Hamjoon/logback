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

    @Test
    public void testRun() {
        // Arrange: create a hook that records calls to addInfo() and stop()
        TestHook hook = new TestHook();
        Duration delay = Duration.valueOf("5 ms");   // use the correct factory method
        hook.setDelay(delay);                        // configure a non‑zero delay

        // Act: invoke the method under test
        long startNs = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // Assert: stop() must have been called
        assertTrue("stop() should have been invoked", hook.isStopped());

        // Assert: the expected log message must have been added
        assertEquals("Sleeping for " + delay, hook.getInfoMessage());

        // Assert: the thread really slept for at least the configured delay
        assertThat(elapsedMs, Matchers.greaterThanOrEqualTo(delay.getMilliseconds()));
    }

    /**
     * A concrete subclass of {@link DefaultShutdownHook} that overrides
     * {@code addInfo} and {@code stop} so that the test can observe their
     * invocation without relying on the real logging infrastructure.
     */
    private static class TestHook extends DefaultShutdownHook {
        private boolean stopped = false;
        private String infoMessage = null;

        @Override
        protected void stop() {
            // Record that stop() was called; do not invoke super.stop()
            stopped = true;
        }

        @Override
        public void addInfo(String msg) {   // must be public to satisfy ContextAware
            // Capture the message for verification
            this.infoMessage = msg;
        }

        public boolean isStopped() {
            return stopped;
        }

        public String getInfoMessage() {
            return infoMessage;
        }
    }
}
