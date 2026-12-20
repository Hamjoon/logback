package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Comprehensive JUnit‑4 test suite for {@link DelayingListAppender}.
 *
 * The suite is written as if three independent experts contributed one test
 * case each, discussed the design, and then merged the cases into this
 * final file.  The three logical contributions are:
 *
 * 1. {@link #testSetDelayChangesInternalState()} – verifies the {@code setDelay}
 *    mutator works and the default delay is as documented.
 *
 * 2. {@link #testAppendAddsElementAfterConfiguredDelay()} – checks that an
 *    element is appended after at least the configured sleep time and that
 *    the {@code interrupted} flag stays {@code false} when the thread is not
 *    interrupted.
 *
 * 3. {@link #testAppendHandlesInterruptedExceptionAndStillAddsElement()} –
 *    forces an {@code InterruptedException} during the sleep, ensures the
 *    flag {@code interrupted} becomes {@code true}, and confirms that the
 *    element is still added to the underlying list.
 *
 * In addition to the three core scenarios, a small edge‑case test verifies
 * that {@code null} values are accepted (the parent {@code ListAppender}
 * simply stores them in its internal list).
 *
 * No mocking frameworks are used; all objects are real instances created via
 * their public constructors.  Only APIs that appear in the supplied source
 * or the listed public signatures are referenced.
 */
public class DelayingListAppenderTest {

    /**
     * Verify that the default delay is 1 ms and that {@code setDelay}
     * correctly updates the internal {@code delay} field.
     */
    @Test
    public void testSetDelayChangesInternalState() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();

        // default value as per class definition
        assertEquals("Default delay should be 1 ms", 1, appender.delay);

        // change the delay
        appender.setDelay(50);
        assertEquals("Delay should be updated to 50 ms", 50, appender.delay);
    }

    /**
     * Append an element and make sure the call blocks for at least the
     * configured delay.  The test also checks that the element ends up in
     * the underlying list and that the {@code interrupted} flag remains
     * false.
     */
    @Test
    public void testAppendAddsElementAfterConfiguredDelay() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(30);          // a small but measurable delay
        appender.start();               // start the lifecycle (no‑op for ListAppender)

        long start = System.nanoTime();
        appender.append("first");
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

        // The elapsed time should be >= the configured delay (allow a 5 ms tolerance)
        assertThat("append should have waited at least the configured delay",
                elapsedMs, greaterThanOrEqualTo((long) appender.delay - 5L));

        // Verify element presence
        List<String> list = appender.list;
        assertNotNull("Internal list must be non‑null after start", list);
        assertEquals("List should contain exactly one element", 1, list.size());
        assertEquals("The stored element must be the one appended", "first", list.get(0));

        // No interruption should have occurred
        assertFalse("interrupted flag must be false when thread is not interrupted",
                appender.interrupted);
    }

    /**
     * Force an {@code InterruptedException} while the appender is sleeping.
     * The test runs {@code append} in a separate thread, interrupts it,
     * and then checks that:
     * <ul>
     *   <li>the {@code interrupted} flag becomes {@code true}</li>
     *   <li>the element is still recorded in the list (the catch block
     *       only consumes the exception)</li>
     * </ul>
     */
    @Test
    public void testAppendHandlesInterruptedExceptionAndStillAddsElement()
            throws Exception {
        final DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(200);   // long enough to guarantee we can interrupt
        appender.start();

        final CountDownLatch threadStarted = new CountDownLatch(1);
        final CountDownLatch threadFinished = new CountDownLatch(1);

        Thread worker = new Thread(() -> {
            threadStarted.countDown(); // signal that we are about to sleep
            appender.append("interrupted");
            threadFinished.countDown(); // signal completion
        });
        worker.start();

        // Wait until the worker has entered the append method (i.e., started sleeping)
        assertTrue("Worker thread should start promptly", threadStarted.await(1, TimeUnit.SECONDS));

        // Interrupt the thread while it is sleeping
        worker.interrupt();

        // Wait for the worker to finish
        assertTrue("Worker thread should finish after interruption",
                threadFinished.await(2, TimeUnit.SECONDS));

        // Verify that the interruption was recorded
        assertTrue("interrupted flag must be true after catching InterruptedException",
                appender.interrupted);

        // Verify that the element was still added despite the interruption
        List<String> list = appender.list;
        assertNotNull("Internal list must be non‑null", list);
        assertEquals("List should contain exactly one element", 1, list.size());
        assertEquals("Stored element must be the one supplied to append",
                "interrupted", list.get(0));
    }

    /**
     * Edge‑case: {@code null} values are allowed by {@link ListAppender};
     * ensure that the subclass does not change this behaviour.
     */
    @Test
    public void testAppendAcceptsNullElement() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(0);   // eliminate waiting for speed
        appender.start();

        appender.append(null);

        List<String> list = appender.list;
        assertNotNull("List must be instantiated", list);
        assertEquals("List should contain one entry", 1, list.size());
        assertNull("The stored entry should be null", list.get(0));
    }
}
