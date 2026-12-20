package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DelayingListAppenderTest {

    /**
     * Helper that creates a fresh, started appender.
     */
    private DelayingListAppender<String> createStartedAppender() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();               // LifeCycle start – required before doAppend
        return appender;
    }

    @Test
    public void defaultDelayIsOneMillisecondAndElementIsAppended() {
        DelayingListAppender<String> appender = createStartedAppender();

        long start = System.currentTimeMillis();
        appender.doAppend("first");
        long elapsed = System.currentTimeMillis() - start;

        // The element must be stored in the underlying list
        assertNotNull(appender.list);
        assertEquals(1, appender.list.size());
        assertEquals("first", appender.list.get(0));

        // The default delay is 1 ms – we allow a small tolerance because of scheduler granularity
        assertTrue("Elapsed time should be at least 1 ms, was " + elapsed, elapsed >= 1);
    }

    @Test
    public void setDelayChangesSleepDuration() {
        DelayingListAppender<String> appender = createStartedAppender();
        int expectedDelay = 120; // milliseconds
        appender.setDelay(expectedDelay);

        long start = System.currentTimeMillis();
        appender.doAppend("delayed");
        long elapsed = System.currentTimeMillis() - start;

        assertEquals(1, appender.list.size());
        assertEquals("delayed", appender.list.get(0));

        // The elapsed time should be greater than or equal to the configured delay
        assertTrue("Elapsed time should be >= " + expectedDelay + " ms, was " + elapsed,
                elapsed >= expectedDelay);
    }

    @Test
    public void zeroDelayResultsInNoVisibleSleep() {
        DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(0);

        long start = System.currentTimeMillis();
        appender.doAppend("no-wait");
        long elapsed = System.currentTimeMillis() - start;

        assertEquals(1, appender.list.size());
        assertEquals("no-wait", appender.list.get(0));

        // With zero delay the call should return almost immediately (tolerance 10 ms)
        assertTrue("Elapsed time should be less than 10 ms, was " + elapsed, elapsed < 10);
    }

    @Test
    public void interruptedDuringSleepSetsInterruptedFlag() throws InterruptedException {
        final DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(200); // long enough to guarantee the thread is sleeping

        Thread worker = new Thread(() -> {
            // This call will block inside Thread.sleep()
            appender.doAppend("interrupted");
        });

        // Start the thread and immediately interrupt it
        worker.start();
        // Give the thread a tiny moment to enter the sleep state
        Thread.sleep(10);
        worker.interrupt();

        // Wait for the worker to finish
        worker.join();

        // The appender must have recorded that an interruption happened
        assertTrue("Interrupted flag should be true after sleep interruption", appender.interrupted);

        // Even though the sleep was interrupted, the element must still be appended
        assertEquals(1, appender.list.size());
        assertEquals("interrupted", appender.list.get(0));
    }

    @Test
    public void multipleAppendsPreserveOrder() {
        DelayingListAppender<String> appender = createStartedAppender();
        appender.setDelay(0); // speed up the test

        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        assertEquals(3, appender.list.size());
        assertThat(appender.list, Matchers.contains("first", "second", "third"));
    }

    @Test
    public void startStopLifecycleBehaviour() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();

        // Before start, isStarted() should be false and doAppend should be a no‑op
        assertFalse(appender.isStarted());
        appender.doAppend("ignored");
        assertTrue(appender.list == null || appender.list.isEmpty());

        // After start, appender works
        appender.start();
        assertTrue(appender.isStarted());
        appender.doAppend("accepted");
        assertEquals(1, appender.list.size());
        assertEquals("accepted", appender.list.get(0));

        // After stop, further appends are ignored
        appender.stop();
        assertFalse(appender.isStarted());
        appender.doAppend("later");
        assertEquals(1, appender.list.size()); // size unchanged
    }
}
