package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link DelayingListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API surface (setDelay, append, public fields).</li>
 *   <li>Typical usage – appending elements and checking the internal list.</li>
 *   <li>Delay handling – ensuring the configured delay is respected.</li>
 *   <li>Edge cases such as zero and negative delays.</li>
 *   <li>Interrupted‑thread scenario – verifying that the {@code interrupted}
 *       flag is set while the element is still appended.</li>
 *   <li>Accumulation of multiple appends.</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are real instances created
 * via their public constructors, as required by the specification.
 */
public class DelayingListAppenderTest {

    /**
     * Verify that {@code setDelay(int)} correctly updates the public {@code delay}
     * field.
     */
    @Test
    public void testSetDelayBasic() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(50);
        assertEquals("Delay should be updated to 50 ms", 50, appender.delay);
    }

    /**
     * Basic functionality: {@code append(E)} should add the element to the
     * underlying list.
     */
    @Test
    public void testAppendAddsElement() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // ListAppender does not require explicit start for the protected append()
        appender.append("test");
        assertNotNull("Internal list must be instantiated", appender.list);
        assertEquals("List size after one append", 1, appender.list.size());
        assertEquals("Element stored in list", "test", appender.list.get(0));
    }

    /**
     * The configured delay should be observed (within a small tolerance).
     */
    @Test
    public void testDelayIsHonored() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(30); // 30 ms

        long start = System.currentTimeMillis();
        appender.append("delayed");
        long elapsed = System.currentTimeMillis() - start;

        // Allow a tiny overhead, but elapsed must be >= the requested delay.
        assertThat("Elapsed time should be at least the configured delay",
                elapsed, greaterThanOrEqualTo(30L));
    }

    /**
     * When the current thread is interrupted, {@code Thread.sleep} throws
     * {@link InterruptedException}. The appender must set {@code interrupted}
     * to {@code true} and still append the element.
     */
    @Test
    public void testInterruptedFlagWhenThreadInterrupted() throws InterruptedException {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(100); // a noticeable delay to guarantee sleep is entered

        Thread current = Thread.currentThread();
        current.interrupt(); // set the interrupt flag before calling append
        try {
            appender.append("interrupted");
        } finally {
            // Clear the interrupt status so it does not affect other tests
            Thread.interrupted();
        }

        assertTrue("Appender should record that it was interrupted", appender.interrupted);
        assertNotNull("List must not be null after append", appender.list);
        assertEquals("Exactly one element should be stored", 1, appender.list.size());
        assertEquals("Stored element must be the one passed to append", "interrupted", appender.list.get(0));
    }

    /**
     * {@code Thread.sleep} throws {@link IllegalArgumentException} for a
     * negative delay. The appender does not guard against this, so the
     * exception propagates.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeDelayThrowsException() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(-5); // illegal value
        appender.append("shouldFail");
    }

    /**
     * Multiple calls to {@code append} should accumulate entries in order.
     */
    @Test
    public void testMultipleAppendsAccumulateList() {
        DelayingListAppender<Integer> appender = new DelayingListAppender<>();
        appender.append(1);
        appender.append(2);
        appender.append(3);

        assertEquals("List should contain three elements", 3, appender.list.size());
        assertThat("Elements must be in insertion order",
                appender.list, contains(1, 2, 3));
    }

    /**
     * A delay of zero should result in virtually no sleeping time.
     */
    @Test
    public void testZeroDelayNoSleep() {
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        appender.setDelay(0);

        long start = System.currentTimeMillis();
        appender.append("zero");
        long elapsed = System.currentTimeMillis() - start;

        // Expect the operation to finish quickly (< 5 ms). The exact threshold
        // is generous to accommodate slow CI environments.
        assertThat("Elapsed time for zero delay should be very small", elapsed, lessThan(5L));
        assertEquals("Element must still be stored", "zero", appender.list.get(0));
    }
}
