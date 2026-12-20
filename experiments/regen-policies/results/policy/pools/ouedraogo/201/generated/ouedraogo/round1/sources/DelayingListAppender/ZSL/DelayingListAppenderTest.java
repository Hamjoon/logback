package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DelayingListAppenderTest {

    /**
     * Verify that the default delay (1 ms) is applied and that the element is stored
     * in the underlying list.
     */
    @Test
    public void defaultDelayAppendsElement() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();                               // initialise internal list
        long before = System.nanoTime();
        appender.append("first");
        long after = System.nanoTime();

        // The element must be present
        assertNotNull("list must be initialised", appender.list);
        assertEquals(1, appender.list.size());
        assertEquals("first", appender.list.get(0));

        // The elapsed time should be at least 1 ms (allow some jitter)
        long elapsedMs = (after - before) / 1_000_000;
        assertTrue("elapsed time should be >= 1 ms, was " + elapsedMs + " ms", elapsedMs >= 1);
        // No interruption should have happened
        assertFalse(appender.interrupted);
    }

    /**
     * Verify that {@code setDelay} changes the sleep duration.
     */
    @Test
    public void setDelayChangesSleepTime() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();

        appender.setDelay(50); // 50 ms
        long before = System.nanoTime();
        appender.append("delayed");
        long after = System.nanoTime();

        long elapsedMs = (after - before) / 1_000_000;
        // Allow 5 ms tolerance because of scheduler jitter
        assertThat(elapsedMs, greaterThanOrEqualTo(45L));

        assertEquals(1, appender.list.size());
        assertEquals("delayed", appender.list.get(0));
        assertFalse(appender.interrupted);
    }

    /**
     * Verify that a zero delay results in a near‑instant append.
     */
    @Test
    public void zeroDelayIsInstant() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();

        appender.setDelay(0);
        long before = System.nanoTime();
        appender.append("now");
        long after = System.nanoTime();

        long elapsedMs = (after - before) / 1_000_000;
        // Should be well under 1 ms
        assertThat(elapsedMs, lessThan(1L));

        assertEquals(1, appender.list.size());
        assertEquals("now", appender.list.get(0));
        assertFalse(appender.interrupted);
    }

    /**
     * Verify that a negative delay causes {@link Thread#sleep(long)} to throw
     * an {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void negativeDelayThrowsException() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();

        appender.setDelay(-10);
        // The following call should propagate the IllegalArgumentException
        appender.append("won't be stored");
    }

    /**
     * Verify that an {@link InterruptedException} occurring during the sleep
     * sets the {@code interrupted} flag but still stores the event.
     */
    @Test
    public void interruptedSleepSetsFlagAndAppends() throws Exception {
        final DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(200); // long enough to be interrupted
        appender.start();

        Thread worker = new Thread(() -> appender.append("interrupted"));
        worker.start();

        // Give the worker a tiny head‑start so it enters sleep()
        Thread.sleep(20);
        // Interrupt the sleeping thread
        worker.interrupt();

        // Wait for the worker to finish
        worker.join();

        // The flag must be true
        assertTrue("interrupted flag should be true after catching InterruptedException", appender.interrupted);
        // The element must still have been appended
        assertEquals(1, appender.list.size());
        assertEquals("interrupted", appender.list.get(0));
    }

    /**
     * Verify that the appender respects the lifecycle: after {@code stop()},
     * {@code doAppend} should not add new events.
     */
    @Test
    public void stopPreventsFurtherAppending() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();
        appender.append("first");
        assertEquals(1, appender.list.size());

        appender.stop();
        assertFalse("Appender should report not started after stop()", appender.isStarted());

        // According to AppenderBase contract, doAppend should be a no‑op when stopped.
        // We invoke doAppend directly to simulate a client call.
        appender.doAppend("second");
        // No new element must be added
        assertEquals("list size must remain unchanged after stop()", 1, appender.list.size());
    }
}
