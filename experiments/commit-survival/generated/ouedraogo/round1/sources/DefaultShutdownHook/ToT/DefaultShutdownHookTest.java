package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultShutdownHookTest {

    /**
     * Helper subclass that records calls to {@code addInfo} and {@code stop}
     * without invoking the real logging infrastructure.
     */
    private static class TestableShutdownHook extends DefaultShutdownHook {
        String infoMessage = null;
        boolean stopped = false;
        long runStartTime = -1L;
        long runEndTime = -1L;

        @Override
        public void addInfo(String msg) {
            this.infoMessage = msg;
        }

        @Override
        protected void stop() {
            this.stopped = true;
        }

        @Override
        public void run() {
            // capture timing around the original implementation
            runStartTime = System.currentTimeMillis();
            super.run();
            runEndTime = System.currentTimeMillis();
        }

        long getRunDurationMillis() {
            if (runStartTime < 0 || runEndTime < 0) {
                return -1L;
            }
            return runEndTime - runStartTime;
        }
    }

    @Test
    public void testDefaultDelay() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        assertThat("Default delay should be the constant DEFAULT_DELAY",
                hook.getDelay(), is(DefaultShutdownHook.DEFAULT_DELAY));
        assertThat("Default delay must be zero milliseconds",
                hook.getDelay().getMilliseconds(), is(0L));
    }

    @Test
    public void testSetDelay() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration newDelay = Duration.buildBySeconds(2.5); // 2500 ms
        hook.setDelay(newDelay);
        assertThat("After setDelay the getter must return the same instance",
                hook.getDelay(), is(newDelay));
        assertThat("Getter must reflect the exact milliseconds",
                hook.getDelay().getMilliseconds(), is(2500L));
    }

    @Test
    public void testRunWithZeroDelay() {
        TestableShutdownHook hook = new TestableShutdownHook();
        // ensure we are using the default (zero) delay
        hook.setDelay(DefaultShutdownHook.DEFAULT_DELAY);
        hook.run();

        assertThat("addInfo must not be called when delay is zero",
                hook.infoMessage, nullValue());
        assertThat("stop must be invoked", hook.stopped, is(true));
        // the run should be essentially instantaneous (< 5 ms)
        assertThat("Run duration should be very small for zero delay",
                hook.getRunDurationMillis(), lessThan(5L));
    }

    @Test
    public void testRunWithPositiveDelay() {
        TestableShutdownHook hook = new TestableShutdownHook();
        Duration delay = Duration.buildByMilliseconds(20); // 20 ms
        hook.setDelay(delay);

        hook.run();

        assertThat("addInfo must be called with the correct message",
                hook.infoMessage, is("Sleeping for " + delay));
        assertThat("stop must be invoked after sleeping", hook.stopped, is(true));

        long elapsed = hook.getRunDurationMillis();
        assertThat("Run duration should be at least the requested delay",
                elapsed, greaterThanOrEqualTo(20L));
        // allow a small overhead but still reasonable (e.g., < 100 ms)
        assertThat("Run duration should not be excessively long",
                elapsed, lessThan(100L));
    }

    @Test
    public void testRunWithNegativeDelay() {
        TestableShutdownHook hook = new TestableShutdownHook();
        // create a Duration with a negative millisecond value
        Duration negativeDelay = new Duration(-10);
        hook.setDelay(negativeDelay);

        hook.run();

        // Negative delay is not > 0, so no sleeping nor info message
        assertThat("addInfo must not be called for negative delay",
                hook.infoMessage, nullValue());
        assertThat("stop must still be invoked", hook.stopped, is(true));
        // Execution should be fast (< 5 ms)
        assertThat("Run duration should be very small for negative delay",
                hook.getRunDurationMillis(), lessThan(5L));
    }
}
