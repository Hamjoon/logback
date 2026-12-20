package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultShutdownHookTest {

    /**
     * Simple concrete subclass that exposes the protected {@code stop()} method
     * from {@link ShutdownHookBase} so that we can verify it was invoked.
     */
    private static class TestableShutdownHook extends DefaultShutdownHook {
        private boolean stopped = false;

        @Override
        protected void stop() {
            stopped = true;            // capture the call
            super.stop();              // keep original behaviour (no‑op in the real class)
        }

        boolean isStopped() {
            return stopped;
        }
    }

    @Test
    public void testDefaultDelayIsZero() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration delay = hook.getDelay();
        assertNotNull("Default delay must not be null", delay);
        assertEquals("Default delay should be 0 ms", 0L, delay.getMilliseconds());
    }

    @Test
    public void testSetAndGetDelay() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration custom = Duration.buildByMilliseconds(250);
        hook.setDelay(custom);
        assertSame("Getter should return the exact instance passed to setter", custom, hook.getDelay());
    }

    @Test
    public void testRunInvokesStopWhenDelayIsZero() {
        TestableShutdownHook hook = new TestableShutdownHook();
        // ensure the default delay (0 ms) is used
        assertEquals(0L, hook.getDelay().getMilliseconds());

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() must have been called", hook.isStopped());
        // With zero delay the method should return almost immediately (tolerance 20 ms)
        assertTrue("run() should not have slept for a noticeable amount of time", elapsedMs < 20);
    }

    @Test
    public void testRunSleepsWhenDelayIsPositive() {
        TestableShutdownHook hook = new TestableShutdownHook();
        Duration delay = Duration.buildByMilliseconds(120);
        hook.setDelay(delay);
        assertEquals(120L, hook.getDelay().getMilliseconds());

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() must have been called after the sleep", hook.isStopped());
        // The elapsed time should be at least the configured delay (allow a small tolerance)
        assertTrue("run() should have slept for at least the configured delay",
                elapsedMs >= 120L);
    }

    @Test(expected = NullPointerException.class)
    public void testRunThrowsNPEWhenDelayIsNull() {
        TestableShutdownHook hook = new TestableShutdownHook();
        // deliberately break the contract by setting a null delay
        hook.setDelay(null);
        // This should raise a NPE because run() dereferences delay
        hook.run();
    }
}
