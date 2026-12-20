package ch.qos.logback.core.read;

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

/**
 * Unit tests for {@link ListAppender}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>initial state of a newly created appender</li>
 *   <li>life‑cycle methods {@code start()}, {@code stop()} and {@code isStarted()}</li>
 *   <li>name handling via {@code setName()} / {@code getName()}</li>
 *   <li>the {@code append} behaviour exercised through {@code doAppend}</li>
 *   <li>handling of {@code null} events</li>
 *   <li>basic {@code toString()} contract</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – only concrete API members that are
 * part of the supplied source or its public signatures are exercised.</p>
 */
public class ListAppenderTest {

    /**
     * Verify that a freshly constructed ListAppender:
     * <ul>
     *   <li>has an empty backing list</li>
     *   <li>has not been started</li>
     *   <li>has no name assigned</li>
     *   <li>exposes a non‑null {@code toString()}</li>
     * </ul>
     */
    @Test
    public void testInitialState() {
        ListAppender<String> appender = new ListAppender<>();

        // The public list field must be instantiated and empty.
        assertNotNull("list should be instantiated", appender.list);
        assertTrue("list should be empty initially", appender.list.isEmpty());

        // Life‑cycle state.
        assertFalse("appender should not be started initially", appender.isStarted());

        // Name handling.
        assertNull("name should be null before it is set", appender.getName());

        // toString() should never return null.
        assertNotNull("toString() must not return null", appender.toString());
    }

    /**
     * Verify that {@code start()} and {@code stop()} correctly toggle the
     * {@code isStarted()} flag and that repeated calls are safe.
     */
    @Test
    public void testStartStopLifecycle() {
        ListAppender<Integer> appender = new ListAppender<>();

        // Start the appender.
        appender.start();
        assertTrue("appender should be started after start()", appender.isStarted());

        // Starting again must keep it started (no exception expected).
        appender.start();
        assertTrue("appender should remain started after a second start()", appender.isStarted());

        // Stop the appender.
        appender.stop();
        assertFalse("appender should not be started after stop()", appender.isStarted());

        // Stopping again must keep it stopped.
        appender.stop();
        assertFalse("appender should remain stopped after a second stop()", appender.isStarted());
    }

    /**
     * Verify that the name can be set and retrieved.
     */
    @Test
    public void testSetGetName() {
        ListAppender<Object> appender = new ListAppender<>();

        String testName = "myTestAppender";
        appender.setName(testName);
        assertEquals("getName() should return the name that was set", testName, appender.getName());

        // Changing the name again should be reflected.
        String newName = "anotherName";
        appender.setName(newName);
        assertEquals("getName() should reflect the most recent name", newName, appender.getName());
    }

    /**
     * Verify that events appended via {@code doAppend} are stored in the public list
     * in the order they were received.
     */
    @Test
    public void testAppendViaDoAppend() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start(); // ensure the appender is started

        String[] events = {"first", "second", "third"};
        for (String ev : events) {
            appender.doAppend(ev);
        }

        // The internal list must contain exactly the events in the same order.
        assertEquals("list size should match number of appended events", events.length, appender.list.size());
        for (int i = 0; i < events.length; i++) {
            assertEquals("event at index " + i + " should match", events[i], appender.list.get(i));
        }
    }

    /**
     * Confirm that a {@code null} event is accepted and stored.
     * (Logback's default behaviour is to add the event to the list; this test guards
     * against accidental regression.)
     */
    @Test
    public void testAppendNullEvent() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        appender.doAppend(null);

        assertEquals("list should contain exactly one element after appending null", 1, appender.list.size());
        assertNull("the stored element should be null", appender.list.get(0));
    }

    /**
     * Verify that the filter‑related API exposed by {@link AppenderBase}
     * behaves as documented for a freshly created appender:
     * <ul>
     *   <li>no filters are attached</li>
     *   <li>the returned copy of the filter list is immutable with respect to the appender's internal state</li>
     * </ul>
     */
    @Test
    public void testFilterApiInitialState() {
        ListAppender<String> appender = new ListAppender<>();

        // Initially there should be no filters attached.
        assertTrue("initial filter list should be empty", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Adding a filter is not possible without a concrete Filter implementation,
        // but we can still verify that clearAllFilters() does not throw and leaves the list empty.
        appender.clearAllFilters();
        assertTrue("filter list should remain empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
