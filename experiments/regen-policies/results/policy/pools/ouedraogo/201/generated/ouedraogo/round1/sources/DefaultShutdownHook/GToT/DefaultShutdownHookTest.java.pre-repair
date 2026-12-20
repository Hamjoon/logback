package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultShutdownHookTest {

    /**
     * A small test‑friendly subclass that records whether {@code stop()} has been called.
     */
    private static class TestableDefaultShutdownHook extends DefaultShutdownHook {
        boolean stopped = false;

        @Override
        protected void stop() {
            stopped = true;               // record the call
            // do **not** invoke super.stop() – we only need to know that it was triggered
        }
    }

    /**
     * Verify that a newly created hook uses the declared default delay (0 ms).
     */
    @Test
    public void testDefaultConstructorUsesDefaultDelay() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        assertEquals("Default delay should be the constant DEFAULT_DELAY",
                DefaultShutdownHook.DEFAULT_DELAY, hook.getDelay());
    }

    /**
     * Verify that {@code setDelay()} correctly stores the supplied {@link Duration}
     * and that {@code getDelay()} returns the same instance.
     */
    @Test
    public void testSetAndGetDelay() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        Duration fiveSeconds = Duration.buildBySeconds(5);
        hook.setDelay(fiveSeconds);
        assertSame("getDelay() must return the exact object supplied to setDelay()", fiveSeconds, hook.getDelay());
    }

    /**
     * When the delay is zero, {@code run()} must **not** sleep and must invoke {@code stop()}.
     */
    @Test
    public void testRunWithoutDelay() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        hook.setDelay(Duration.buildByMilliseconds(0));

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() should have been called", hook.stopped);
        assertTrue("run() with zero delay should return quickly (≤10 ms)", elapsedMs <= 10);
    }

    /**
     * With a positive delay the hook must sleep for at least the requested time
     * (allowing a small tolerance) and then call {@code stop()}.
     */
    @Test
    public void testRunWithPositiveDelay() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        // a short but non‑zero delay – keep the test fast
        Duration delay = Duration.buildByMilliseconds(30);
        hook.setDelay(delay);

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() should have been called after the delay", hook.stopped);
        assertTrue("run() should have slept for at least the configured delay",
                elapsedMs >= delay.getMilliseconds());
        // allow a small overshoot due to scheduling
        assertTrue("run() should not overshoot dramatically (> 5 × delay)", elapsedMs <= delay.getMilliseconds() * 5);
    }

    /**
     * A negative delay is treated like “no delay” (the condition {@code >0} fails).
     * The hook must therefore not sleep but still invoke {@code stop()}.
     */
    @Test
    public void testRunWithNegativeDelay() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        hook.setDelay(new Duration(-100)); // direct constructor, negative value

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() should have been called even with negative delay", hook.stopped);
        assertTrue("run() should return quickly for negative delay (≤10 ms)", elapsedMs <= 10);
    }

    /**
     * Passing {@code null} as the delay leads to a {@link NullPointerException}
     * when {@code run()} accesses {@code delay.getMilliseconds()}.
     */
    @Test(expected = NullPointerException.class)
    public void testRunWithNullDelayThrowsNPE() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        hook.setDelay(null);
        hook.run(); // should throw NPE
    }

    /**
     * If the thread is interrupted before {@code run()} executes,
     * the internal {@code Thread.sleep()} will throw {@link InterruptedException},
     * which the implementation silently swallows.  After the call the interrupt
     * flag must be cleared.
     */
    @Test
    public void testRunInterruptedClearsInterruptFlag() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        hook.setDelay(Duration.buildByMilliseconds(50));

        // interrupt the current thread
        Thread.currentThread().interrupt();
        assertTrue("Thread must be interrupted before call", Thread.currentThread().isInterrupted());

        hook.run(); // should handle the interruption internally

        assertFalse("Thread interrupt flag must be cleared after run()", Thread.currentThread().isInterrupted());
        assertTrue("stop() must still be called despite interruption", hook.stopped);
    }
}
