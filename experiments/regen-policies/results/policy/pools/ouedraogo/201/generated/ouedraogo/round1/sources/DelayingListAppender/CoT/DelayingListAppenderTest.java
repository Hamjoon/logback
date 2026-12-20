package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit 4 test suite for {@link DelayingListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery</li>
 *   <li>Basic functional behaviour of {@code setDelay} and {@code append}</li>
 *   <li>Edge‑case handling such as zero/negative delays</li>
 *   <li>Interrupted sleep handling</li>
 *   <li>Appending {@code null} values</li>
 * </ul>
 */
public class DelayingListAppenderTest {

    /**
     * Lists the public methods of {@code DelayingListAppender}.
     * (This is not a test, just documentation for the first step of the task.)
     */
    // Public methods (including signatures):
    //   public void setDelay(int ms)
    //   public void append(E e)

    /**
     * Verify that {@code setDelay} correctly updates the {@code delay} field.
     */
    @Test
    public void testSetDelayUpdatesField() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start(); // initialise internal structures
        assertEquals(1, appender.delay); // default value

        appender.setDelay(123);
        assertEquals(123, appender.delay);
    }

    /**
     * Basic test that {@code append} adds the element to the underlying list
     * and does not set the {@code interrupted} flag when no interruption occurs.
     */
    @Test
    public void testAppendAddsElement() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();

        appender.append("first");
        List<String> list = appender.list;
        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
        assertFalse(appender.interrupted);
    }

    /**
     * Verify that the configured delay is actually honoured.
     * The test measures elapsed time and expects it to be at least the configured delay.
     */
    @Test
    public void testAppendRespectsDelay() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();

        int expectedDelay = 200; // milliseconds
        appender.setDelay(expectedDelay);

        long start = System.currentTimeMillis();
        appender.append("delayed");
        long elapsed = System.currentTimeMillis() - start;

        // Allow a small tolerance (10 ms) for scheduling jitter.
        assertTrue("Elapsed time " + elapsed + "ms should be >= " + expectedDelay + "ms",
                elapsed >= expectedDelay - 10);
        assertEquals("delayed", appender.list.get(0));
    }

    /**
     * Zero delay should behave like a no‑sleep scenario.
     */
    @Test
    public void testZeroDelay() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();

        appender.setDelay(0);
        long start = System.currentTimeMillis();
        appender.append("zero");
        long elapsed = System.currentTimeMillis() - start;

        assertTrue("Elapsed time should be very small for zero delay", elapsed < 20);
        assertEquals("zero", appender.list.get(0));
    }

    /**
     * A negative delay causes {@link Thread#sleep(long)} to throw
     * {@link IllegalArgumentException}. The appender should propagate this
     * exception (the test expects it).
     */
    @Test
    public void testAppendWithNegativeDelayThrowsException() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();

        appender.setDelay(-50);
        try {
            appender.append("shouldFail");
            fail("Expected IllegalArgumentException due to negative sleep time");
        } catch (IllegalArgumentException expected) {
            // Expected path
        }
    }

    /**
     * When the thread sleeping in {@code append} is interrupted,
     * the appender must set {@code interrupted} to {@code true}
     * and still append the element.
     */
    @Test
    public void testAppendInterruptedSetsFlag() throws InterruptedException {
        final DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();
        appender.setDelay(2000); // long enough to be interrupted

        Thread worker = new Thread(() -> appender.append("interrupted"));
        worker.start();

        // Give the worker a moment to enter sleep
        Thread.sleep(50);
        worker.interrupt(); // cause InterruptedException inside append
        worker.join();

        assertTrue("Appender should have recorded an interruption", appender.interrupted);
        assertEquals(1, appender.list.size());
        assertEquals("interrupted", appender.list.get(0));
    }

    /**
     * Appending a {@code null} value should be stored in the list
     * (ListAppender does not forbid nulls).
     */
    @Test
    public void testAppendNullElement() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.start();

        appender.append(null);
        List<String> list = appender.list;
        assertEquals(1, list.size());
        assertNull(list.get(0));
    }
}
