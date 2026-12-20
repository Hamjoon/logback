package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 tests for {@link DefaultShutdownHook}.
 *
 * The tests verify:
 * <ul>
 *   <li>Default delay value.</li>
 *   <li>Setter / getter behaviour.</li>
 *   <li>run() without a delay – no info message, stop() is invoked.</li>
 *   <li>run() with a positive delay – an info message is logged,
 *       the thread actually sleeps for (approximately) the configured duration,
 *       and stop() is invoked.</li>
 * </ul>
 *
 * To observe the internal calls to {@code addInfo(..)} and {@code stop()},
 * a small test‑specific subclass of {@link DefaultShutdownHook} is used.
 * This subclass overrides the protected methods to record side‑effects without
 * requiring any mocking of Logback’s internal interfaces (which is prohibited
 * by the task instructions).
 */
public class DefaultShutdownHookTest {

    /**
     * Helper subclass that captures calls to {@code addInfo} and {@code stop}
     * without performing the real shutdown logic.
     */
    private static class InstrumentedShutdownHook extends DefaultShutdownHook {
        String lastInfoMessage = null;
        boolean stopInvoked = false;

        @Override
        public void addInfo(String msg) {
            // capture the message for assertions
            this.lastInfoMessage = msg;
            // optionally delegate to the real implementation (no side‑effects needed)
            super.addInfo(msg);
        }

        @Override
        protected void stop() {
            // record that stop() was called; do NOT invoke super.stop()
            this.stopInvoked = true;
        }
    }

    @Test
    public void defaultDelayShouldBeZeroMilliseconds() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expected = DefaultShutdownHook.DEFAULT_DELAY;
        assertEquals("Default delay must match DEFAULT_DELAY constant", expected, hook.getDelay());
        assertEquals("Default delay must be zero milliseconds", 0L, hook.getDelay().getMilliseconds());
    }

    @Test
    public void setDelayShouldUpdateInternalState() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration newDelay = Duration.buildByMilliseconds(123);
        hook.setDelay(newDelay);
        assertEquals("Getter must return the delay that was set", newDelay, hook.getDelay());
        assertEquals("Stored milliseconds must match the value supplied", 123L, hook.getDelay().getMilliseconds());
    }

    @Test
    public void runShouldInvokeStopWhenDelayIsZeroAndNotLogInfo() {
        InstrumentedShutdownHook hook = new InstrumentedShutdownHook();
        // ensure the delay is the default (zero)
        hook.setDelay(DefaultShutdownHook.DEFAULT_DELAY);
        assertEquals(0L, hook.getDelay().getMilliseconds());

        hook.run();

        assertNull("No info message should be logged when delay is zero", hook.lastInfoMessage);
        assertTrue("stop() must be invoked", hook.stopInvoked);
    }

    @Test
    public void runShouldSleepAndLogInfoWhenDelayIsPositive() {
        InstrumentedShutdownHook hook = new InstrumentedShutdownHook();
        // a tiny positive delay to keep the test fast
        Duration positiveDelay = Duration.buildByMilliseconds(5);
        hook.setDelay(positiveDelay);
        assertThat("Delay must be greater than zero", hook.getDelay().getMilliseconds(), greaterThan(0L));

        long start = System.currentTimeMillis();
        hook.run();
        long elapsed = System.currentTimeMillis() - start;

        // Verify that an info message containing the delay was logged
        assertNotNull("An info message must be logged for a positive delay", hook.lastInfoMessage);
        assertThat("Info message should contain the word 'Sleeping'", hook.lastInfoMessage, containsString("Sleeping for"));
        assertThat("Info message should contain the string representation of the delay",
                hook.lastInfoMessage, containsString(positiveDelay.toString()));

        // Verify that the thread actually slept for at least the configured amount
        assertThat("Thread should have slept for at least the configured delay",
                elapsed, greaterThanOrEqualTo(positiveDelay.getMilliseconds()));

        // Verify that stop() was still invoked after the sleep
        assertTrue("stop() must be invoked after sleeping", hook.stopInvoked);
    }
}
