package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultShutdownHookTest {

    /**
     * Helper subclass that records calls to {@code addInfo} and {@code stop}
     * so that we can assert on the internal behaviour of {@code run()} without
     * using any mocking framework.
     */
    private static class TestableDefaultShutdownHook extends DefaultShutdownHook {
        String lastInfoMessage = null;
        boolean stoppedCalled = false;

        @Override
        public void addInfo(String msg) {
            this.lastInfoMessage = msg;
        }

        @Override
        protected void stop() {
            this.stoppedCalled = true;
        }
    }

    // -----------------------------------------------------------------------
    // 1. Public API extraction (for documentation / verification)
    // -----------------------------------------------------------------------
    //   - DefaultShutdownHook()
    //   - Duration getDelay()
    //   - void setDelay(Duration delay)
    //   - void run()
    //   - public static final Duration DEFAULT_DELAY
    // -----------------------------------------------------------------------

    @Test
    public void testDefaultDelayIsZero() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        assertNotNull("Default delay must not be null", hook.getDelay());
        assertEquals("Default delay should be the constant DEFAULT_DELAY",
                DefaultShutdownHook.DEFAULT_DELAY, hook.getDelay());
        assertEquals("Default delay must be 0 ms",
                0L, hook.getDelay().getMilliseconds());
    }

    @Test
    public void testSetAndGetDelay() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        Duration d = Duration.buildByMilliseconds(123);
        hook.setDelay(d);
        assertEquals("Getter should return the value set by setter", d, hook.getDelay());
    }

    @Test
    public void testRunWithZeroDelayDoesNotSleepOrLogInfo() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        hook.setDelay(Duration.buildByMilliseconds(0));

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() should have been called", hook.stoppedCalled);
        assertNull("addInfo should not be called for zero delay", hook.lastInfoMessage);
        assertThat("run() should return quickly for zero delay", elapsedMs, lessThan(50L));
    }

    @Test
    public void testRunWithPositiveDelayLogsInfoAndStops() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        Duration delay = Duration.buildByMilliseconds(50);
        hook.setDelay(delay);

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("stop() should have been called", hook.stoppedCalled);
        assertNotNull("addInfo should have been called for positive delay", hook.lastInfoMessage);
        assertThat("Info message should contain the string representation of the delay",
                hook.lastInfoMessage, containsString(delay.toString()));
        // We allow a small tolerance because the JVM scheduler may introduce slight variation.
        assertThat("Elapsed time should be at least the configured delay",
                elapsedMs, greaterThanOrEqualTo(delay.getMilliseconds()));
    }

    @Test
    public void testRunHandlesInterruptedExceptionGracefully() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        Duration delay = Duration.buildByMilliseconds(100);
        hook.setDelay(delay);

        // Interrupt the current thread before invoking run()
        Thread.currentThread().interrupt();
        assertTrue("Thread should be interrupted before run()", Thread.currentThread().isInterrupted());

        hook.run();

        // After catching InterruptedException, the hook should have cleared the interrupt flag
        assertFalse("Thread interrupt flag should be cleared after run()", Thread.currentThread().isInterrupted());
        assertTrue("stop() must still be called even when sleep is interrupted", hook.stoppedCalled);
        assertNotNull("addInfo should still be called before sleeping", hook.lastInfoMessage);
    }

    @Test(expected = NullPointerException.class)
    public void testRunWithNullDelayThrowsNPE() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        hook.setDelay(null); // deliberately set to null
        hook.run(); // should throw NPE when accessing delay.getMilliseconds()
    }

    @Test
    public void testRunWithNegativeDelayBehavesAsZero() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        Duration negativeDelay = Duration.buildByMilliseconds(-10);
        hook.setDelay(negativeDelay);

        hook.run();

        assertTrue("stop() should still be called", hook.stoppedCalled);
        assertNull("addInfo must not be called for negative delay", hook.lastInfoMessage);
    }

    @Test
    public void testSetDelayAcceptsVariousDurationFactories() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();

        Duration dSec = Duration.buildBySeconds(2);
        hook.setDelay(dSec);
        assertEquals(2000L, hook.getDelay().getMilliseconds());

        Duration dMin = Duration.buildByMinutes(1);
        hook.setDelay(dMin);
        assertEquals(60_000L, hook.getDelay().getMilliseconds());

        Duration dHour = Duration.buildByHours(0.5);
        hook.setDelay(dHour);
        assertEquals(30 * 60_000L, hook.getDelay().getMilliseconds());

        Duration dDay = Duration.buildByDays(1);
        hook.setDelay(dDay);
        assertEquals(24 * 60 * 60_000L, hook.getDelay().getMilliseconds());
    }
}
