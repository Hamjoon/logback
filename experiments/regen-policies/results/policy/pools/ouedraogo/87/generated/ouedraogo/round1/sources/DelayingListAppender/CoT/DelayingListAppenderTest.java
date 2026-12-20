package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Public methods of {@link DelayingListAppender}:
 * <ul>
 *   <li>void setDelay(int ms)</li>
 *   <li>void append(E e)</li>
 * </ul>
 *
 * The class also inherits {@code start()}, {@code stop()}, {@code isStarted()},
 * and the public field {@code List<E> list} from {@link ListAppender}.
 */
public class DelayingListAppenderTest {

    /**
     * Basic test that {@code setDelay} updates the {@code delay} field.
     */
    @Test
    public void testSetDelayUpdatesField() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(123);
        assertEquals("Delay should be updated by setDelay()", 123, appender.delay);
    }

    /**
     * Basic test that {@code append} stores the element in the underlying list.
     */
    @Test
    public void testAppendAddsElement() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();                         // initialise internal structures
        appender.append("first");
        assertNotNull("List should be initialised after start()", appender.list);
        assertThat(appender.list, hasSize(1));
        assertEquals("Element should be stored", "first", appender.list.get(0));
    }

    /**
     * Edge‑case: delay set to zero should not cause any sleep and still append correctly.
     */
    @Test
    public void testAppendWithZeroDelay() {
        DelayingListAppender<Integer> appender = new DelayingListAppender<>();
        appender.setDelay(0);
        appender.start();
        long start = System.nanoTime();
        appender.append(42);
        long durationNs = System.nanoTime() - start;
        // The operation should be very fast (well under 1 ms)
        assertTrue("Append with zero delay should be fast", durationNs < TimeUnit.MILLISECONDS.toNanos(1));
        assertThat(appender.list, contains(42));
    }

    /**
     * Edge‑case: a negative delay results in {@link IllegalArgumentException}
     * from {@link Thread#sleep(long)} which is not caught by the class.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAppendWithNegativeDelayThrowsException() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(-5);   // illegal value
        appender.start();
        appender.append("should fail");
    }

    /**
     * Edge‑case: when the thread executing {@code append} is interrupted,
     * the {@code interrupted} flag must be set to {@code true} and the element
     * must still be added to the list.
     */
    @Test
    public void testInterruptedFlagSetWhenThreadInterrupted() throws Exception {
        final DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(2000); // long enough to be interrupted
        appender.start();

        final CountDownLatch startedLatch = new CountDownLatch(1);
        Thread t = new Thread(() -> {
            startedLatch.countDown(); // signal that we are about to call append
            appender.append("interrupted‑msg");
        });

        t.start();
        // Ensure the thread has entered the append method (or is about to)
        assertTrue("Thread should start quickly", startedLatch.await(1, TimeUnit.SECONDS));

        // Give the thread a tiny window to actually be sleeping, then interrupt
        Thread.sleep(10);
        t.interrupt();

        // Wait for the thread to finish
        t.join(3000);

        // Verify that the interruption was recorded
        assertTrue("interrupted flag must be true after catching InterruptedException", appender.interrupted);
        // The message should still be present in the list despite the interruption
        assertThat("List must contain the element even when interrupted", appender.list, contains("interrupted‑msg"));
    }
}
