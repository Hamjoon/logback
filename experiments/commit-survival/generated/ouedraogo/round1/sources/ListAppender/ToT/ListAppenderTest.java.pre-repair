package ch.qos.logback.core.read;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal usage – appender started, events are recorded in order.</li>
 *   <li>Lifecycle handling – events are ignored after the appender is stopped.</li>
 *   <li>Edge cases – appending {@code null}, duplicate values and name handling.</li>
 *   <li>Basic contract of {@code getName()}, {@code setName()} and {@code toString()}.</li>
 * </ul>
 *
 * Only the public API that appears in the supplied source or the listed
 * dependency signatures is used; no mocking or subclassing of library types.
 */
public class ListAppenderTest {

    /**
     * Verify that, once started, the appender records events in the same order
     * they are appended via {@code doAppend}.
     */
    @Test
    public void testAppendWhenStarted() {
        ListAppender<String> appender = new ListAppender<>();
        appender.setName("standardTest");
        appender.start();                       // LifeCycle start
        assertTrue("Appender should be started", appender.isStarted());

        String first = "first-event";
        String second = "second-event";

        // The public method that triggers the protected {@code append}
        appender.doAppend(first);
        appender.doAppend(second);

        List<String> captured = appender.list;
        assertEquals("Two events should have been captured", 2, captured.size());
        assertEquals("First event mismatch", first, captured.get(0));
        assertEquals("Second event mismatch", second, captured.get(1));
    }

    /**
     * After {@code stop()} the appender must ignore further events.
     * The internal list should remain unchanged.
     */
    @Test
    public void testDoNotAppendWhenStopped() {
        ListAppender<Integer> appender = new ListAppender<>();
        appender.start();
        assertTrue(appender.isStarted());

        appender.doAppend(42);
        assertEquals("One event should be present before stopping", 1, appender.list.size());

        // Stop the lifecycle – further events are dropped
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());

        appender.doAppend(99);
        assertEquals("No new events should be added after stop()", 1, appender.list.size());
        assertEquals("Existing event must remain unchanged", Integer.valueOf(42), appender.list.get(0));
    }

    /**
     * The {@code ListAppender} does not guard against {@code null} values;
     * a {@code null} event should be added to the internal list.
     */
    @Test
    public void testAppendNullEvent() {
        ListAppender<Object> appender = new ListAppender<>();
        appender.start();

        appender.doAppend(null);

        assertEquals("List should contain exactly one element", 1, appender.list.size());
        assertNull("The stored element must be null", appender.list.get(0));
    }

    /**
     * Verify that the name handling inherited from {@link AppenderBase}
     * works as expected and that {@code toString()} returns a non‑null value.
     */
    @Test
    public void testNameAndToString() {
        ListAppender<String> appender = new ListAppender<>();
        appender.setName("myAppender");
        assertEquals("Getter should return the name set via setName()", "myAppender", appender.getName());

        // The concrete {@code toString()} implementation is not specified;
        // we only assert that it does not return {@code null} and contains the name.
        String description = appender.toString();
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the appender name", description, Matchers.containsString("myAppender"));
    }

    /**
     * Stress test: append a large number of events to ensure the internal list
     * grows correctly and maintains order.
     */
    @Test
    public void testLargeNumberOfEvents() {
        ListAppender<Integer> appender = new ListAppender<>();
        appender.start();

        final int COUNT = 10_000;
        for (int i = 0; i < COUNT; i++) {
            appender.doAppend(i);
        }

        assertEquals("All events should be captured", COUNT, appender.list.size());
        // Spot‑check first, middle and last entries
        assertEquals(Integer.valueOf(0), appender.list.get(0));
        assertEquals(Integer.valueOf(COUNT / 2), appender.list.get(COUNT / 2));
        assertEquals(Integer.valueOf(COUNT - 1), appender.list.get(COUNT - 1));
    }
}
