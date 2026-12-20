package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultShutdownHookTest {

    /**
     * A concrete subclass of {@link DefaultShutdownHook} that records
     * calls to {@code stop()} and {@code addInfo(String)} so that the
     * behaviour of {@link DefaultShutdownHook#run()} can be verified
     * without using any mocking framework.
     */
    private static class TestableShutdownHook extends DefaultShutdownHook {
        boolean stopped = false;
        String lastInfoMessage = null;

        @Override
        protected void stop() {
            // Record that the protected stop() method was invoked.
            stopped = true;
        }

        @Override
        public void addInfo(String msg) {
            // Capture the informational message that the hook would log.
            lastInfoMessage = msg;
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // Not used in these tests – delegate to the single‑arg version.
            addInfo(msg);
        }
    }

    /**
     * Verify that a newly created hook reports the default delay.
     */
    @Test
    public void testDefaultDelay() {
        TestableShutdownHook hook = new TestableShutdownHook();
        assertThat("Default delay should be the constant DEFAULT_DELAY",
                hook.getDelay(), is(DefaultShutdownHook.DEFAULT_DELAY));
    }

    /**
     * Verify that {@code setDelay()} correctly updates the internal state
     * and that {@code getDelay()} returns the same instance.
     */
    @Test
    public void testSetAndGetDelay() {
        TestableShutdownHook hook = new TestableShutdownHook();
        Duration twoSeconds = Duration.buildBySeconds(2);
        hook.setDelay(twoSeconds);
        assertThat("Delay after setDelay should be the same instance",
                hook.getDelay(), is(twoSeconds));
    }

    /**
     * When the delay is zero the hook must not sleep, must not log an
     * informational message and must still stop the context.
     */
    @Test
    public void testRunWithoutDelay() {
        TestableShutdownHook hook = new TestableShutdownHook();
        // explicitly set zero delay to avoid relying on the default
        hook.setDelay(Duration.buildByMilliseconds(0));

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() should have been invoked", hook.stopped);
        assertNull("No info message should be logged when delay is zero", hook.lastInfoMessage);
        assertThat("run() should return quickly when delay is zero", elapsedMs, lessThan(20L));
    }

    /**
     * When a positive delay is configured the hook must log a message,
     * sleep for at least the requested amount of time and then stop the
     * context.
     */
    @Test
    public void testRunWithDelay() {
        TestableShutdownHook hook = new TestableShutdownHook();
        // a small but non‑zero delay – large enough to be measurable reliably
        Duration delay = Duration.buildByMilliseconds(50);
        hook.setDelay(delay);

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() should have been invoked after the sleep", hook.stopped);
        assertEquals("Info message should contain the delay description",
                "Sleeping for " + delay, hook.lastInfoMessage);
        // Allow a small tolerance because the thread scheduler may wake up a bit early.
        assertThat("run() should have slept for at least the configured delay",
                elapsedMs, greaterThanOrEqualTo(45L));
    }

    /**
     * Supplying {@code null} as the delay should cause a {@link NullPointerException}
     * when {@code run()} attempts to dereference it.
     */
    @Test(expected = NullPointerException.class)
    public void testRunWithNullDelay() {
        TestableShutdownHook hook = new TestableShutdownHook();
        hook.setDelay(null);   // illegal but allowed by the API; will NPE later
        hook.run();            // NPE expected on delay.getMilliseconds()
    }
}
