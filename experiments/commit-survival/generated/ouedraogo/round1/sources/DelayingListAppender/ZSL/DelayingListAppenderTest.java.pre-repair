package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * Comprehensive JUnit 4 tests for {@link DelayingListAppender}.
 * The tests verify:
 * <ul>
 *   <li>Default delay behavior.</li>
 *   <li>Custom delay configuration via {@code setDelay}.</li>
 *   <li>Correct handling of {@link InterruptedException} during the sleep.</li>
 *   <li>That the underlying {@link ListAppender} correctly stores appended events.</li>
 * </ul>
 */
public class DelayingListAppenderTest {

    /**
     * Verify that the default delay (1 ms) is applied and that an element is stored
     * in the internal list after {@code append}.
     */
    @Test
    public void testDefaultDelayAndAppend() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // Ensure the appender is started so that the internal list is created.
        appender.start();

        long start = System.nanoTime();
        appender.append("first");
        long durationMs = (System.nanoTime() - start) / 1_000_000L;

        // The default delay is 1 ms; allow a small tolerance.
        assertThat("Delay should be at least 1 ms", durationMs, greaterThanOrEqualTo(1L));
        assertFalse("Interrupted flag must be false for a normal append", appender.interrupted);

        List<String> stored = appender.list;
        assertNotNull("Internal list must be instantiated", stored);
        assertEquals("Exactly one element should have been stored", 1, stored.size());
        assertEquals("Stored element must match the appended value", "first", stored.get(0));
    }

    /**
     * Verify that {@code setDelay} changes the sleep duration.
     */
    @Test
    public void testSetDelayChangesSleepTime() {
        DelayingListAppender<Integer> appender = new DelayingListAppender<>();
        appender.start();

        // Set a noticeable delay.
        appender.setDelay(150); // 150 ms

        long start = System.nanoTime();
        appender.append(42);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // The elapsed time should be close to the configured delay (±20 ms tolerance).
        assertThat("Elapsed time should be at least the configured delay",
                elapsedMs, greaterThanOrEqualTo(150L));
        assertThat("Elapsed time should not be excessively larger than the delay",
                elapsedMs, lessThan(200L));

        assertFalse("Interrupted flag must be false when not interrupted", appender.interrupted);
        assertEquals("Stored integer must be 42", Integer.valueOf(42), appender.list.get(0));
    }

    /**
     * Verify that an {@link InterruptedException} during the sleep is caught,
     * the {@code interrupted} flag is set, and the event is still appended.
     */
    @Test
    public void testInterruptedSleepHandling() throws Exception {
        final DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(200); // 200 ms to give us time to interrupt
        appender.start();

        Thread worker = new Thread(() -> appender.append("interrupted"));
        worker.start();

        // Give the worker a moment to enter sleep.
        Thread.sleep(50);
        // Interrupt while it is sleeping.
        worker.interrupt();

        // Wait for the worker to finish.
        worker.join();

        // Verify that the flag was set.
        assertTrue("Interrupted flag must be true after catching InterruptedException", appender.interrupted);

        // Verify that the element was still stored despite the interruption.
        List<String> stored = appender.list;
        assertNotNull("Internal list must be instantiated", stored);
        assertEquals("One element should have been stored", 1, stored.size());
        assertEquals("Stored element must be the one passed to append", "interrupted", stored.get(0));
    }

    /**
     * Verify that multiple successive appends respect the configured delay for each call.
     * The total elapsed time should be approximately the sum of individual delays.
     */
    @Test
    public void testMultipleAppendsAccumulateDelay() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(80); // 80 ms per append
        appender.start();

        long start = System.nanoTime();
        appender.append("a");
        appender.append("b");
        appender.append("c");
        long totalMs = (System.nanoTime() - start) / 1_000_000L;

        // Expected minimum total delay = 3 * 80 = 240 ms.
        assertThat("Total elapsed time should be at least the cumulative delay",
                totalMs, greaterThanOrEqualTo(240L));

        // Verify all elements are stored in order.
        List<String> stored = appender.list;
        assertEquals("Three elements should have been stored", 3, stored.size());
        assertEquals("First element", "a", stored.get(0));
        assertEquals("Second element", "b", stored.get(1));
        assertEquals("Third element", "c", stored.get(2));
    }

    /**
     * Verify that setting the delay to zero results in a near‑instant append.
     */
    @Test
    public void testZeroDelayIsInstant() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(0);
        appender.start();

        long start = System.nanoTime();
        appender.append("fast");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // With zero delay, the operation should complete in less than 5 ms on any reasonable machine.
        assertThat("Append with zero delay should be fast", elapsedMs, lessThan(5L));
        assertFalse("Interrupted flag must remain false", appender.interrupted);
        assertEquals("Element must be stored", "fast", appender.list.get(0));
    }
}
