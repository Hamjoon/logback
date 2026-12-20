package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DelayingListAppenderTest {

    /**
     * Verify that {@link DelayingListAppender#setDelay(int)} correctly updates the
     * internal {@code delay} field.
     */
    @Test
    public void testSetDelayUpdatesField() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // default delay is 1
        assertEquals(1, appender.delay);

        appender.setDelay(0);
        assertEquals(0, appender.delay);

        appender.setDelay(42);
        assertEquals(42, appender.delay);
    }

    /**
     * The {@code append} method should honour the configured delay.
     * We measure the elapsed time and verify it is at least the delay.
     */
    @Test
    public void testAppendRespectsDelay() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(50);          // 50 ms delay – short enough for a test
        appender.start();               // initialise internal list

        long start = System.nanoTime();
        appender.append("first");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // The elapsed time must be >= the configured delay (allow a small tolerance)
        assertThat(elapsedMs, greaterThanOrEqualTo(45L));
        assertFalse(appender.interrupted);

        // The element must have been recorded in the underlying ListAppender
        assertNotNull(appender.list);
        assertEquals(1, appender.list.size());
        assertEquals("first", appender.list.get(0));
    }

    /**
     * When the delay is set to zero the append should be effectively instantaneous.
     */
    @Test
    public void testAppendWithZeroDelayIsImmediate() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(0);
        appender.start();

        long start = System.nanoTime();
        appender.append("now");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // With zero delay we expect the operation to take less than 5 ms on any machine.
        assertThat(elapsedMs, lessThan(5L));
        assertFalse(appender.interrupted);
        assertEquals(1, appender.list.size());
        assertEquals("now", appender.list.get(0));
    }

    /**
     * If the sleeping thread is interrupted, the {@code interrupted} flag must become true,
     * but the element still has to be appended.
     */
    @Test
    public void testAppendHandlesInterruptedException() throws Exception {
        final DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(200); // long enough to be interrupted safely
        appender.start();

        Thread worker = new Thread(() -> appender.append("interrupted"));
        worker.start();

        // Give the worker a moment to enter Thread.sleep()
        Thread.sleep(20);
        worker.interrupt(); // cause InterruptedException inside append
        worker.join();

        // The flag must be set, and the element must still be present.
        assertTrue("interrupted flag should be true", appender.interrupted);
        assertEquals(1, appender.list.size());
        assertEquals("interrupted", appender.list.get(0));
    }

    /**
     * Appending a {@code null} element should be accepted and stored in the list.
     */
    @Test
    public void testAppendNullElement() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(0);
        appender.start();

        appender.append(null);

        assertEquals(1, appender.list.size());
        assertNull(appender.list.get(0));
        assertFalse(appender.interrupted);
    }

    /**
     * Multiple appends must retain insertion order.
     */
    @Test
    public void testMultipleAppendsPreserveOrder() {
        DelayingListAppender<Integer> appender = new DelayingListAppender<>();
        appender.setDelay(0);
        appender.start();

        for (int i = 0; i < 5; i++) {
            appender.append(i);
        }

        assertEquals(5, appender.list.size());
        for (int i = 0; i < 5; i++) {
            assertEquals(Integer.valueOf(i), appender.list.get(i));
        }
    }

    /**
     * Verify that the appender can be started and stopped without affecting the
     * delay logic. This also checks that {@code isStarted()} reports the correct state.
     */
    @Test
    public void testLifecycleStartStop() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.append("alive");
        assertEquals(1, appender.list.size());

        appender.stop();
        assertFalse(appender.isStarted());

        // After stop, doAppend should be a no‑op; using the protected append directly still works.
        appender.append("afterStop");
        // The internal list is still accessible; the element is added because we called the
        // protected method directly, which does not check lifecycle state.
        assertEquals(2, appender.list.size());
    }
}
