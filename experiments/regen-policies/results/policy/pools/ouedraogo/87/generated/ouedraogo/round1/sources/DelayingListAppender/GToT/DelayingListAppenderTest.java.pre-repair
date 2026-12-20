package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DelayingListAppender}.
 *
 * <p>This file was produced by a collaborative “expert” exercise that
 *   1. listed the public API of the class,
 *   2. created a basic test for each method,
 *   3. identified edge‑cases and exception scenarios,
 *   4. added dedicated tests for those scenarios,
 *   5. merged everything into a single test class.</p>
 *
 * <p>The tests rely solely on the public API that is visible in the
 *   supplied source code and its direct dependencies – no additional
 *   libraries (e.g. mocking frameworks) are used.</p>
 */
public class DelayingListAppenderTest {

    /* -----------------------------------------------------------
     *  Public methods of DelayingListAppender (extracted)
     * -----------------------------------------------------------
     *
     *  1. void setDelay(int ms)
     *  2. void append(E e)          // overrides ListAppender.append
     *
     *  The class also inherits the public fields
     *      - int  delay   (default 1)
     *      - boolean interrupted (default false)
     *  from its own definition.
     */

    /**
     * Basic sanity test: {@code setDelay} must change the internal delay
     * value that influences the sleep time of {@code append}.
     */
    @Test
    public void testSetDelayChangesDelay() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // default delay is 1 ms – we change it to 0 and verify behaviour
        appender.setDelay(0);
        appender.start();               // required by AppenderBase
        long start = System.nanoTime();
        appender.append("zero‑delay");
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        // With a delay of 0 the elapsed time should be very small (<5 ms)
        assertTrue("append should not be delayed when delay == 0", elapsedMs < 5);
        assertEquals(1, appender.list.size());
        assertEquals("zero‑delay", appender.list.get(0));
    }

    /**
     * Verify that {@code append} stores the supplied element in the
     * underlying list (the primary functional contract of ListAppender).
     */
    @Test
    public void testAppendAddsElement() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(0);           // avoid waiting in the test
        appender.start();

        appender.append("hello");
        List<String> list = appender.list;
        assertNotNull("list must be initialised by ListAppender", list);
        assertEquals(1, list.size());
        assertEquals("hello", list.get(0));
    }

    /**
     * Edge case – a positive delay must actually cause the thread to pause.
     * The test measures the elapsed time and expects it to be at least the
     * configured delay (with a small tolerance for scheduling jitter).
     */
    @Test
    public void testDelayIsHonoured() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        int configuredDelay = 50;               // milliseconds
        appender.setDelay(configuredDelay);
        appender.start();

        long before = System.nanoTime();
        appender.append("delayed");
        long after = System.nanoTime();

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(after - before);
        // Allow a 10 ms tolerance on the lower side
        assertTrue("append should have waited at least " + configuredDelay + " ms",
                elapsedMs >= configuredDelay - 10);
        assertEquals(1, appender.list.size());
        assertEquals("delayed", appender.list.get(0));
    }

    /**
     * Edge case – a negative delay causes {@link Thread#sleep(long)} to throw
     * {@link IllegalArgumentException}. The {@code append} implementation only
     * catches {@link InterruptedException}, so the exception must propagate.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeDelayThrowsException() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(-5);          // illegal value
        appender.start();

        // The following call is expected to throw IllegalArgumentException
        appender.append("won’t‑be‑added");
    }

    /**
     * Edge case – when the sleeping thread is interrupted, the
     * {@code interrupted} flag must become {@code true} and the element must
     * still be appended to the list.
     */
    @Test
    public void testInterruptedDuringSleepSetsFlag() throws Exception {
        final DelayingListAppender<String> appender = new DelayingListAppender<>();
        // Use a delay long enough to guarantee we can interrupt the thread
        appender.setDelay(200);
        appender.start();

        final CountDownLatch threadStarted = new CountDownLatch(1);
        Thread t = new Thread(() -> {
            threadStarted.countDown();               // signal that we entered append()
            appender.append("interrupted‑msg");
        });

        t.start();
        // Wait until the thread has entered the append method (and is sleeping)
        assertTrue("thread should start promptly", threadStarted.await(100, TimeUnit.MILLISECONDS));

        // Interrupt while it is sleeping
        t.interrupt();

        // Wait for the thread to finish
        t.join(1000);

        // Verify that the flag was set and the element is present
        assertTrue("interrupted flag must be true after catching InterruptedException",
                appender.interrupted);
        assertEquals(1, appender.list.size());
        assertEquals("interrupted‑msg", appender.list.get(0));
    }

    /**
     * Verify that the appender works correctly after being stopped and
     * restarted – a typical lifecycle scenario.
     */
    @Test
    public void testLifecycleStartStopStart() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(0);
        // first start
        appender.start();
        appender.append("first");
        // stop
        appender.stop();
        // after stop, doAppend should be a no‑op; we use append directly which
        // bypasses the LifeCycle guard, so we restart to be safe
        appender.start();
        appender.append("second");

        assertEquals(2, appender.list.size());
        assertEquals("first", appender.list.get(0));
        assertEquals("second", appender.list.get(1));
    }
}
