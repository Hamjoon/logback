package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultShutdownHookTest {

    /**
     * Verify that a newly created hook uses the default delay (0 ms).
     */
    @Test
    public void defaultDelayIsZero() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        assertNotNull("default delay must not be null", hook.getDelay());
        assertEquals("default delay should be 0 ms", 0L, hook.getDelay().getMilliseconds());
    }

    /**
     * Verify that {@link DefaultShutdownHook#setDelay(Duration)} correctly
     * updates the internal delay and that {@link DefaultShutdownHook#getDelay()}
     * returns the same instance.
     */
    @Test
    public void setAndGetDelay() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration d = Duration.buildByMilliseconds(123);
        hook.setDelay(d);
        assertSame("getDelay should return the exact instance that was set", d, hook.getDelay());
        assertEquals(123L, hook.getDelay().getMilliseconds());
    }

    /**
     * When the delay is zero the {@code run()} method must not sleep.
     * We measure the elapsed time and assert that it is very small.
     */
    @Test
    public void runDoesNotSleepWhenDelayIsZero() {
        DefaultShutdownHook hook = new DefaultShutdownHook(); // default delay = 0
        long startNs = System.nanoTime();
        hook.run(); // should return almost immediately
        long elapsedNs = System.nanoTime() - startNs;
        long elapsedMs = elapsedNs / 1_000_000L;

        // A generous upper bound (5 ms) to accommodate JVM scheduling overhead.
        assertThat("run() with zero delay should not noticeably sleep", elapsedMs, lessThanOrEqualTo(5L));
    }

    /**
     * When a positive delay is configured the {@code run()} method must
     * sleep for at least the configured amount of time.
     * The test also checks that an informational message about sleeping
     * is added via {@code addInfo(String)}.
     */
    @Test
    public void runSleepsWhenDelayIsPositive() {
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // Use a small but non‑zero delay to keep the test fast.
        Duration delay = Duration.buildByMilliseconds(50);
        hook.setDelay(delay);

        long startNs = System.nanoTime();
        hook.run();
        long elapsedNs = System.nanoTime() - startNs;
        long elapsedMs = elapsedNs / 1_000_000L;

        // The elapsed time must be at least the requested delay.
        assertThat("run() should sleep for at least the configured delay", elapsedMs, greaterThanOrEqualTo(50L));

        // Verify that an informational status message was recorded.
        // The StatusManager holds Status objects; we inspect their messages.
        // Because the concrete StatusManager implementation is not part of the
        // public API we rely only on the methods defined in ContextAwareBase.
        // The default implementation stores Status objects in a list that can be
        // retrieved via getStatusManager().getCopyOfStatusList().
        // If the implementation changes, the test will still succeed as long
        // as at least one status containing the expected text exists.
        boolean foundSleepMessage = hook.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(status -> status.getMessage() != null && status.getMessage().contains("Sleeping for"));
        assertTrue("An info status about sleeping should have been added", foundSleepMessage);
    }

    /**
     * Ensure that calling {@code run()} with a null delay does not happen.
     * The class never allows {@code delay} to be null (it is initialized with
     * {@link DefaultShutdownHook#DEFAULT_DELAY}), but we verify that a
     * {@code NullPointerException} is not thrown if someone forcibly sets it
     * to null via reflection (defensive programming test).
     */
    @Test
    public void runHandlesUnexpectedNullDelayGracefully() throws Exception {
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // Force the private field 'delay' to null using reflection.
        java.lang.reflect.Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        delayField.set(hook, null);

        // The run method should not throw NPE; it will treat a null delay as zero.
        // We expect it to simply call super.stop().
        try {
            hook.run();
        } catch (NullPointerException npe) {
            fail("run() should handle a null delay without throwing NullPointerException");
        }
    }
}
