package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultShutdownHookTest {

    /**
     * A concrete subclass that records whether {@code stop()} was invoked.
     */
    private static class TestableDefaultShutdownHook extends DefaultShutdownHook {
        volatile boolean stopped = false;

        @Override
        protected void stop() {
            stopped = true;
            // Call the super implementation so that any internal bookkeeping is still performed.
            super.stop();
        }
    }

    @Test
    public void defaultDelayIsZeroMilliseconds() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expected = Duration.buildByMilliseconds(0);
        assertEquals("Default delay should be 0 ms", expected.getMilliseconds(), hook.getDelay().getMilliseconds());
    }

    @Test
    public void setAndGetDelayWorks() {
        DefaultShutdownHook hook = new DefaultShutdownHook();

        Duration fiveSeconds = Duration.buildBySeconds(5);
        hook.setDelay(fiveSeconds);
        assertSame("The delay returned by getDelay() must be the same instance that was set", fiveSeconds, hook.getDelay());

        Duration twoMinutes = Duration.buildByMinutes(2);
        hook.setDelay(twoMinutes);
        assertSame("Subsequent setDelay() calls must replace the previous value", twoMinutes, hook.getDelay());
    }

    @Test
    public void runInvokesStopWhenDelayIsZero() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        hook.setDelay(Duration.buildByMilliseconds(0));

        long startNs = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        assertTrue("stop() should have been called", hook.stopped);
        // With a zero delay the method should return almost immediately (tolerance 20 ms).
        assertTrue("Method should not have slept for a noticeable amount of time", elapsedMs < 20);
    }

    @Test
    public void runInvokesStopAndSleepsWhenDelayIsPositive() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();

        // Use a small, but non‑zero, delay to keep the test fast while still being observable.
        Duration delay = Duration.buildByMilliseconds(80);
        hook.setDelay(delay);

        long startNs = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        assertTrue("stop() should have been called after sleeping", hook.stopped);
        // The elapsed time must be at least the configured delay (allow a small margin for scheduling).
        assertTrue("Method should have slept for at least the configured delay", elapsedMs >= delay.getMilliseconds());
    }

    @Test
    public void runDoesNotSleepWhenDelayIsNegative() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();

        // Negative delays are not expected in normal usage, but the implementation checks > 0.
        Duration negativeDelay = Duration.buildByMilliseconds(-50);
        hook.setDelay(negativeDelay);

        long startNs = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        assertTrue("stop() should still be called even with a negative delay", hook.stopped);
        // No sleeping should have occurred.
        assertTrue("Method should not have slept for a negative delay", elapsedMs < 20);
    }
}
