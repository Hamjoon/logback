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
 *   <li>Public method signatures.</li>
 *   <li>Basic functional behavior (delay handling, list population).</li>
 *   <li>Edge cases such as zero and negative delays.</li>
 *   <li>Interrupted‑thread scenario.</li>
 * </ul>
 */
public class DelayingListAppenderTest {

    /**
     * Public methods of {@link DelayingListAppender}:
     * <pre>
     *   void setDelay(int ms)
     *   void append(E e)          // overrides ListAppender.append
     * </pre>
     */

    /**
     * Verify that the default delay (1 ms) does not prevent the element
     * from being added to the underlying list.
     */
    @Test
    public void testAppendWithDefaultDelay() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();                         // initialise the internal list
        assertFalse(appender.interrupted);

        appender.append("first");
        List<String> list = appender.list;
        assertNotNull("List should be initialised after start()", list);
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
        assertFalse("Interrupted flag must stay false", appender.interrupted);
    }

    /**
     * Verify that {@code setDelay} changes the sleep duration and that a
     * zero‑millisecond delay works as expected.
     */
    @Test
    public void testSetDelayZero() {
        DelayingListAppender<Integer> appender = new DelayingListAppender<>();
        appender.start();
        appender.setDelay(0);                     // no wait
        appender.append(42);
        assertEquals(1, appender.list.size());
        assertEquals(Integer.valueOf(42), appender.list.get(0));
        assertFalse(appender.interrupted);
    }

    /**
     * Verify that a positive delay is honoured (the test only checks that the
     * method returns without throwing; timing assertions are avoided because
     * they are flaky on CI environments).
     */
    @Test
    public void testSetDelayPositive() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();
        appender.setDelay(50);                    // 50 ms delay
        long start = System.currentTimeMillis();
        appender.append("delayed");
        long elapsed = System.currentTimeMillis() - start;

        // The elapsed time should be at least the configured delay.
        // A small tolerance is allowed for scheduling jitter.
        assertTrue("Elapsed time should be >= 45 ms", elapsed >= 45);
        assertEquals("delayed", appender.list.get(0));
        assertFalse(appender.interrupted);
    }

    /**
     * Verify that a negative delay causes {@link Thread#sleep(long)} to throw
     * {@link IllegalArgumentException}. The exception propagates out of {@code append}
     * because it is not caught by the implementation.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAppendWithNegativeDelayThrows() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();
        appender.setDelay(-10);                   // illegal value
        appender.append("will fail");
    }

    /**
     * Verify that when the thread executing {@code append} is interrupted,
     * the {@code interrupted} flag is set to {@code true} and the element is still
     * appended to the list.
     */
    @Test
    public void testAppendInterrupted() throws Exception {
        final DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();
        appender.setDelay(1000);                  // long enough to interrupt

        Thread worker = new Thread(() -> appender.append("interrupted"));
        worker.start();

        // Give the worker thread a moment to enter sleep, then interrupt it.
        Thread.sleep(50);
        worker.interrupt();

        // Wait for the worker to finish.
        worker.join();

        // The element must have been added despite the interruption.
        assertEquals(1, appender.list.size());
        assertEquals("interrupted", appender.list.get(0));

        // The flag should be true because the sleep was interrupted.
        assertTrue("interrupted flag should be true after interruption", appender.interrupted);
    }

    /**
     * Verify that multiple successive calls to {@code append} correctly accumulate
     * elements in the internal list and that the {@code interrupted} flag remains
     * unchanged when no interruption occurs.
     */
    @Test
    public void testMultipleAppends() {
        DelayingListAppender<Integer> appender = new DelayingListAppender<>();
        appender.start();
        appender.setDelay(5);
        appender.append(1);
        appender.append(2);
        appender.append(3);

        List<Integer> list = appender.list;
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(2), list.get(1));
        assertEquals(Integer.valueOf(3), list.get(2));
        assertFalse(appender.interrupted);
    }
}
