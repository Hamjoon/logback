package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultShutdownHookTest {

    /* ---------------------------------------------------------------------- */
    /*  List of public methods (including signatures) of DefaultShutdownHook */
    /* ---------------------------------------------------------------------- */
    // public DefaultShutdownHook()
    // public Duration getDelay()
    // public void setDelay(Duration delay)
    // public void run()
    // public static final Duration DEFAULT_DELAY

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructor_initialDelayIsDefault() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        assertEquals("Default delay should be DEFAULT_DELAY",
                DefaultShutdownHook.DEFAULT_DELAY, hook.getDelay());
    }

    @Test
    public void testGetAndSetDelay() {
        DefaultShutdownHook hook = new DefaultShutdownHook();

        Duration fiveSeconds = Duration.buildBySeconds(5);
        hook.setDelay(fiveSeconds);

        assertEquals("Delay returned by getDelay() must match the value set",
                fiveSeconds, hook.getDelay());
    }

    @Test
    public void testRunWithZeroDelayDoesNotSleep() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        // ensure delay is zero
        hook.setDelay(Duration.buildByMilliseconds(0));

        long start = System.nanoTime();
        hook.run();
        long elapsedNanos = System.nanoTime() - start;

        // 5 ms tolerance – the method should return almost immediately
        assertTrue("run() with zero delay should return quickly",
                elapsedNanos < 5_000_000L);
    }

    @Test
    public void testRunWithPositiveDelaySleepsAtLeastSpecifiedTime() {
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // small delay to keep the test fast
        Duration delay = Duration.buildByMilliseconds(30);
        hook.setDelay(delay);

        long start = System.nanoTime();
        hook.run();
        long elapsedNanos = System.nanoTime() - start;

        long expectedNanos = delay.getMilliseconds() * 1_000_000L;
        // allow a small overhead (5 ms) because of thread scheduling
        assertTrue("run() should sleep for at least the configured delay",
                elapsedNanos >= expectedNanos);
        assertTrue("run() should not take excessively longer than delay",
                elapsedNanos < expectedNanos + 5_000_000L);
    }

    @Test
    public void testRunWithNegativeDelayBehavesLikeZero() {
        DefaultShutdownHook hook = new DefaultShutdownHook();

        Duration negative = Duration.buildByMilliseconds(-10);
        hook.setDelay(negative);

        long start = System.nanoTime();
        hook.run();
        long elapsedNanos = System.nanoTime() - start;

        // Should behave as if delay were zero – return quickly
        assertTrue("run() with negative delay must not sleep",
                elapsedNanos < 5_000_000L);
    }

    @Test
    public void testRunWhenThreadIsInterruptedDoesNotPropagateException() {
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // Use a small positive delay to force the sleep path
        hook.setDelay(Duration.buildByMilliseconds(20));

        Thread current = Thread.currentThread();
        boolean wasInterrupted = current.isInterrupted();
        try {
            current.interrupt(); // set the interrupt flag
            // run() catches InterruptedException and ignores it – no exception should escape
            hook.run();
        } finally {
            // restore original interrupt status to avoid side‑effects on other tests
            if (!wasInterrupted) {
                current.interrupted(); // clear the flag
            }
        }
        // If we reach here, no exception was thrown – the test passes
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case / exception tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testRunThrowsNPEWhenDelayIsNull() {
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // deliberately set the internal delay to null – this is allowed by the setter
        // (the setter does not guard against null)
        hook.setDelay(null);

        // The next call should attempt to dereference the null and throw NPE
        hook.run();
    }

    @Test
    public void testDefaultDelayConstantIsZeroMilliseconds() {
        assertEquals("DEFAULT_DELAY must represent 0 milliseconds",
                0L, DefaultShutdownHook.DEFAULT_DELAY.getMilliseconds());
    }
}
