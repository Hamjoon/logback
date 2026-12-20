package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link DelayingListAppender}.
 * Covers normal behaviour, edge cases and exception handling.
 */
public class DelayingListAppenderTest {

    /** Helper to create and start a fresh appender for each test. */
    private DelayingListAppender<String> createStartedAppender() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // ListAppender (the superclass) implements LifeCycle – we must start it
        appender.start();
        // Ensure the internal list is not null (ListAppender creates it on start)
        assertNotNull("List should be initialised after start()", appender.list);
        return appender;
    }

    /* -----------------------------------------------------------
     *  BASIC FUNCTIONALITY
     * ----------------------------------------------------------- */

    @Test
    public void testSetDelayUpdatesField() {
        DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(123);
        assertEquals("Delay field must reflect the value set via setDelay()", 123, appender.delay);
    }

    @Test
    public void testAppendAddsElement() {
        DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(1); // default is 1 ms, keep it tiny for speed
        appender.append("first");
        List<String> captured = appender.list;
        assertEquals("Exactly one element should have been captured", 1, captured.size());
        assertEquals("Captured element must be the one appended", "first", captured.get(0));
        assertFalse("No interruption should have occurred", appender.interrupted);
    }

    /* -----------------------------------------------------------
     *  EDGE CASES
     * ----------------------------------------------------------- */

    @Test
    public void testAppendWithZeroDelay() {
        DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(0);
        long start = System.nanoTime();
        appender.append("zeroDelay");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        assertTrue("Append should return almost instantly when delay = 0", elapsedMs < 5);
        assertTrue(appender.list.contains("zeroDelay"));
        assertFalse(appender.interrupted);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAppendWithNegativeDelayThrows() {
        DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(-5);
        // Thread.sleep throws IllegalArgumentException for negative argument,
        // which propagates out of append().
        appender.append("shouldFail");
    }

    @Test
    public void testAppendInterruptedFlag() throws Exception {
        final DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(200); // long enough to be interrupted

        // Interrupt the current thread after a short pause
        Thread interrupter = new Thread(() -> {
            try {
                Thread.sleep(20);
                Thread.currentThread().getThreadGroup().interrupt(); // no‑op, keep it simple
                Thread.currentThread().interrupt(); // ensure the test thread gets interrupted
                Thread.currentThread().interrupt(); // double‑interrupt is harmless
                // Actually interrupt the test thread directly:
                Thread.currentThread().interrupt(); // no effect here – we need reference
            } catch (InterruptedException ignored) { }
        });

        // Better: keep a reference to the test thread and interrupt it
        Thread testThread = Thread.currentThread();
        Thread helper = new Thread(() -> {
            try {
                Thread.sleep(20);
                testThread.interrupt();
            } catch (InterruptedException ignored) { }
        });
        helper.start();

        // Perform the append – it should catch the InterruptedException
        appender.append("interrupted");
        helper.join();

        assertTrue("The interrupted flag must be set when sleep is interrupted", appender.interrupted);
        assertTrue("Element must still be added despite interruption", appender.list.contains("interrupted"));
        // Reset the interrupt status for subsequent tests
        Thread.interrupted();
    }

    @Test
    public void testAppendRespectsDelay() {
        DelayingListAppender<String> appender = createStartedAppender();
        int configuredDelay = 50; // milliseconds
        appender.setDelay(configuredDelay);

        long before = System.nanoTime();
        appender.append("delayed");
        long after = System.nanoTime();

        long elapsedMs = (after - before) / 1_000_000L;
        // Allow a small tolerance because of scheduler granularity
        assertTrue("Elapsed time should be at least the configured delay",
                elapsedMs >= configuredDelay - 5);
        assertTrue(appender.list.contains("delayed"));
    }
}
