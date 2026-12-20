package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultShutdownHookTest {

    /** 
     * Verify that a newly created DefaultShutdownHook reports the default delay.
     */
    @Test
    public void testDefaultDelayIsZero() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        assertEquals("Default delay should be the constant DEFAULT_DELAY",
                DefaultShutdownHook.DEFAULT_DELAY, hook.getDelay());
        assertEquals("Default delay in milliseconds must be 0",
                0L, hook.getDelay().getMilliseconds());
    }

    /** 
     * Verify that setDelay correctly updates the internal delay value.
     */
    @Test
    public void testSetDelayUpdatesValue() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration newDelay = Duration.buildByMilliseconds(123);
        hook.setDelay(newDelay);
        assertEquals("Delay after setter must be the same instance that was set",
                newDelay, hook.getDelay());
        assertEquals(123L, hook.getDelay().getMilliseconds());
    }

    /** 
     * Run with a delay of 0 ms – the method should return almost immediately.
     */
    @Test
    public void testRunWithZeroDelayIsFast() {
        DefaultShutdownHook hook = new DefaultShutdownHook(); // delay = 0 by default
        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        // Allow a small overhead, but it must be well below 10 ms.
        assertTrue("run() with zero delay should be fast (<=10 ms)", elapsedMs <= 10);
    }

    /** 
     * Run with a positive delay – the method should sleep at least that long.
     */
    @Test
    public void testRunWithPositiveDelaySleeps() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        // Use a tiny but measurable delay to keep the test fast.
        Duration delay = Duration.buildByMilliseconds(20);
        hook.setDelay(delay);

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        assertTrue("run() should have slept for at least the configured delay",
                elapsedMs >= delay.getMilliseconds());
    }

    /** 
     * Run with a negative delay – the implementation treats it as “no sleep”.
     */
    @Test
    public void testRunWithNegativeDelayDoesNotSleep() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration negativeDelay = Duration.buildByMilliseconds(-10);
        hook.setDelay(negativeDelay);

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        // Should behave like zero delay (i.e., be fast)
        assertTrue("run() with negative delay should not sleep", elapsedMs <= 10);
    }

    /** 
     * Passing {@code null} to setDelay should cause a NPE when run() is invoked,
     * because the implementation dereferences the field without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testRunWithNullDelayThrowsNPE() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        hook.setDelay(null); // illegal but allowed by signature
        hook.run(); // expected to throw NPE
    }

    /** 
     * Verify that an {@link InterruptedException} during sleep is swallowed.
     * The thread running the hook is interrupted shortly after it starts sleeping;
     * the method must complete without propagating the exception.
     */
    @Test
    public void testRunInterruptedDuringSleep() throws Exception {
        final DefaultShutdownHook hook = new DefaultShutdownHook();
        // Use a delay long enough to be interruptible but short enough for the test.
        hook.setDelay(Duration.buildByMilliseconds(100));

        Thread runner = new Thread(new Runnable() {
            @Override
            public void run() {
                hook.run(); // should handle interruption internally
            }
        });

        runner.start();

        // Give the thread a moment to enter sleep, then interrupt it.
        Thread.sleep(20);
        runner.interrupt();

        // Wait for the thread to finish; it must terminate normally.
        runner.join(200);
        assertFalse("Thread should have terminated after interruption", runner.isAlive());
    }
}
