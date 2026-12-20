package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;

import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link DelayingListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>default delay behavior</li>
 *   <li>custom delay via {@code setDelay}</li>
 *   <li>order preservation of appended events</li>
 *   <li>handling of {@code null} events</li>
 *   <li>interruption of the sleeping thread – the {@code interrupted}
 *       flag must be set and the event must still be appended.</li>
 * </ul>
 */
public class DelayingListAppenderTest {

    /**
     * Helper method to create and start a {@link DelayingListAppender}.
     */
    private DelayingListAppender<String> createStartedAppender() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();               // initialise the internal list
        return appender;
    }

    @Test
    public void testAppendUsesDefaultDelay() throws Exception {
        DelayingListAppender<String> appender = createStartedAppender();

        long start = System.nanoTime();
        appender.append("first");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // The default delay is 1 ms – allow a small tolerance because of scheduling.
        assertTrue("append should have taken at least 1 ms", elapsedMs >= 1);
        assertEquals(1, appender.list.size());
        assertEquals("first", appender.list.get(0));
    }

    @Test
    public void testSetDelayAffectsSleepDuration() throws Exception {
        DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(50); // 50 ms

        long start = System.nanoTime();
        appender.append("delayed");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertTrue("append should have been delayed ~50 ms (actual: " + elapsedMs + " ms)",
                elapsedMs >= 45); // tolerate a few ms under‑run
        assertEquals(1, appender.list.size());
        assertEquals("delayed", appender.list.get(0));
    }

    @Test
    public void testMultipleAppendsPreserveOrder() {
        DelayingListAppender<String> appender = createStartedAppender();

        appender.append("one");
        appender.append("two");
        appender.append("three");

        List<String> captured = appender.list;
        assertEquals(3, captured.size());
        assertEquals("one",   captured.get(0));
        assertEquals("two",   captured.get(1));
        assertEquals("three", captured.get(2));
    }

    @Test
    public void testAppendNullEvent() {
        DelayingListAppender<String> appender = createStartedAppender();

        appender.append(null);

        assertEquals(1, appender.list.size());
        assertNull(appender.list.get(0));
    }

    @Test
    public void testInterruptedDuringSleepSetsFlagAndAppends() throws Exception {
        final DelayingListAppender<String> appender = createStartedAppender();
        // Use a relatively long delay so we have time to interrupt.
        appender.setDelay(200); // 200 ms

        Thread worker = new Thread(() -> appender.append("interrupted"));
        worker.start();

        // Give the worker a little time to enter sleep, then interrupt.
        Thread.sleep(20);
        worker.interrupt();

        // Wait for the worker to finish.
        worker.join();

        // The appender must have recorded the interruption.
        assertTrue("interrupted flag should be true after catching InterruptedException",
                appender.interrupted);

        // The event must still be present in the list.
        assertEquals(1, appender.list.size());
        assertEquals("interrupted", appender.list.get(0));
    }

    @Test
    public void testZeroDelayDoesNotSleep() throws Exception {
        DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(0);

        long start = System.nanoTime();
        appender.append("zero");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // With zero delay the method should return almost instantly.
        assertTrue("append with zero delay should be fast (elapsed: " + elapsedMs + " ms)",
                elapsedMs < 5);
        assertEquals(1, appender.list.size());
        assertEquals("zero", appender.list.get(0));
    }
}
