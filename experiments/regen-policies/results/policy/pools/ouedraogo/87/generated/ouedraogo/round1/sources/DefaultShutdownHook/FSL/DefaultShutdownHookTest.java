package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultShutdownHookTest {

    /**
     * Helper subclass that records calls to {@code addInfo} and {@code stop}.
     */
    private static class RecordingShutdownHook extends DefaultShutdownHook {
        private String lastInfoMessage = null;
        private boolean stopCalled = false;

        @Override
        public void addInfo(String msg) {
            // capture the message instead of delegating to the real implementation
            this.lastInfoMessage = msg;
        }

        @Override
        protected void stop() {
            // record that stop() was invoked
            this.stopCalled = true;
        }

        String getLastInfoMessage() {
            return lastInfoMessage;
        }

        boolean isStopCalled() {
            return stopCalled;
        }
    }

    @Test
    public void defaultDelayIsZero() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        assertNotNull("Default delay should never be null", hook.getDelay());
        assertEquals("Default delay must be 0 ms", 0L, hook.getDelay().getMilliseconds());
    }

    @Test
    public void setDelayUpdatesInternalState() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration d = Duration.buildByMilliseconds(123);
        hook.setDelay(d);
        assertSame("The delay object returned by getDelay() should be the one set", d, hook.getDelay());
        assertEquals(123L, hook.getDelay().getMilliseconds());
    }

    @Test
    public void runWithoutDelayInvokesStopImmediately() {
        RecordingShutdownHook hook = new RecordingShutdownHook();
        // ensure the delay is the default (0 ms)
        assertEquals(0L, hook.getDelay().getMilliseconds());

        long start = System.nanoTime();
        hook.run();
        long elapsedNanos = System.nanoTime() - start;

        assertTrue("stop() should have been called", hook.isStopCalled());
        assertNull("addInfo should not be called when delay is 0", hook.getLastInfoMessage());
        // With zero delay the method should return almost instantly (tolerance 5 ms)
        assertThat(TimeUnit.NANOSECONDS.toMillis(elapsedNanos), lessThanOrEqualTo(5L));
    }

    @Test
    public void runWithPositiveDelaySleepsAndThenStops() {
        RecordingShutdownHook hook = new RecordingShutdownHook();
        Duration delay = Duration.buildByMilliseconds(50); // 50 ms
        hook.setDelay(delay);

        long start = System.nanoTime();
        hook.run();
        long elapsedNanos = System.nanoTime() - start;
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(elapsedNanos);

        assertTrue("stop() must be called after the sleep", hook.isStopCalled());

        // Verify that a sleep message was logged
        String info = hook.getLastInfoMessage();
        assertNotNull("addInfo should have been called with a sleep message", info);
        assertThat(info, containsString("Sleeping for"));
        assertThat(info, containsString(delay.toString()));

        // The elapsed time should be at least the requested delay (allow a small jitter)
        assertThat("The thread should have slept for at least the configured delay",
                elapsedMs, greaterThanOrEqualTo(50L));
    }

    // Utility conversion to avoid importing java.util.concurrent.TimeUnit in each test
    private static enum TimeUnit {
        NANOSECONDS {
            long toMillis(long nanos) { return nanos / 1_000_000L; }
        };
        abstract long toMillis(long value);
    }
}
