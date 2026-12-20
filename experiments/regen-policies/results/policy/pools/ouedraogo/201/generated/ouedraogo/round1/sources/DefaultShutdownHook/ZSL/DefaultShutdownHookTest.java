package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultShutdownHookTest {

    /**
     * A test‑specific subclass that records calls to {@code addInfo}
     * and {@code stop}.  This allows us to verify the behaviour of
     * {@link DefaultShutdownHook#run()} without relying on the internal
     * logging infrastructure.
     */
    private static class TestableDefaultShutdownHook extends DefaultShutdownHook {
        final List<String> infoMessages = new ArrayList<>();
        boolean stopped = false;

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // not needed for these tests – just record the message
            infoMessages.add(msg);
        }

        @Override
        protected void stop() {
            stopped = true;
        }
    }

    @Test
    public void defaultDelayIsZero() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration delay = hook.getDelay();
        assertNotNull("Delay must never be null", delay);
        assertEquals("Default delay should be zero milliseconds",
                0L, delay.getMilliseconds());
        assertSame("Default delay should be the constant DEFAULT_DELAY",
                DefaultShutdownHook.DEFAULT_DELAY, delay);
    }

    @Test
    public void setDelayUpdatesInternalState() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        Duration newDelay = Duration.buildByMilliseconds(123);
        hook.setDelay(newDelay);
        assertEquals("Delay should be updated to the value set via setDelay()",
                123L, hook.getDelay().getMilliseconds());
    }

    @Test
    public void runWithZeroDelayDoesNotSleepAndStopsContext() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        hook.setDelay(Duration.buildByMilliseconds(0));

        long startNs = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // No sleeping message should have been logged
        assertTrue("addInfo should not be called for zero delay", hook.infoMessages.isEmpty());

        // The protected stop() implementation must have been invoked
        assertTrue("stop() must be called", hook.stopped);

        // Execution should be essentially instantaneous (< 10 ms)
        assertThat("run() should not introduce noticeable delay", elapsedMs, lessThan(10L));
    }

    @Test
    public void runWithPositiveDelayLogsMessageSleepsAndStopsContext() {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        long requestedDelayMs = 50L;
        hook.setDelay(Duration.buildByMilliseconds(requestedDelayMs));

        long startNs = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // Verify that a sleeping message was logged
        assertEquals("Exactly one info message should be logged", 1, hook.infoMessages.size());
        String loggedMsg = hook.infoMessages.get(0);
        assertThat("Logged message should contain the word 'Sleeping for'",
                loggedMsg, containsString("Sleeping for"));
        assertThat("Logged message should contain the delay value",
                loggedMsg, containsString(Long.toString(requestedDelayMs)));

        // Verify that stop() was invoked
        assertTrue("stop() must be called after sleeping", hook.stopped);

        // The elapsed time should be at least the requested delay (allowing a small tolerance)
        assertThat("run() should have slept for at least the configured delay",
                elapsedMs, greaterThanOrEqualTo(requestedDelayMs - 5L));
    }

    @Test
    public void runHandlesInterruptedExceptionGracefully() throws InterruptedException {
        TestableDefaultShutdownHook hook = new TestableDefaultShutdownHook();
        long requestedDelayMs = 30L;
        hook.setDelay(Duration.buildByMilliseconds(requestedDelayMs));

        // Interrupt the current thread before invoking run()
        Thread.currentThread().interrupt();

        long startNs = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // Clear the interrupt flag for the rest of the JVM
        Thread.interrupted();

        // The method should still have logged the sleeping message and called stop()
        assertEquals(1, hook.infoMessages.size());
        assertTrue("stop() must be called even when sleep is interrupted", hook.stopped);

        // Because the thread was already interrupted, sleep may return immediately.
        // The test only verifies that no exception propagates and execution continues.
        assertThat(elapsedMs, lessThanOrEqualTo(requestedDelayMs + 20L));
    }
}
