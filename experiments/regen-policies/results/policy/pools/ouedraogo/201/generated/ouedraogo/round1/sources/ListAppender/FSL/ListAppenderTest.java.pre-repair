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
import java.util.List;

/**
 * Unit tests for {@link ListAppender}. The tests verify the
 * lifecycle handling inherited from {@link AppenderBase},
 * the name handling, and the core list‑appending behaviour.
 */
public class ListAppenderTest {

    /** Verify that a freshly created ListAppender has the expected default state. */
    @Test
    public void testInitialState() {
        ListAppender<String> appender = new ListAppender<>();

        // the public list field must be non‑null and empty
        assertNotNull("list should be instantiated", appender.list);
        assertTrue("list should be empty initially", appender.list.isEmpty());

        // LifeCycle defaults
        assertFalse("appender should not be started before start()", appender.isStarted());

        // name defaults to null
        assertNull("name should be null before setName()", appender.getName());
    }

    /** Verify that start() / stop() correctly toggle the started flag. */
    @Test
    public void testStartStopLifecycle() {
        ListAppender<Integer> appender = new ListAppender<>();

        assertFalse(appender.isStarted());

        appender.start();
        assertTrue("after start() appender must be started", appender.isStarted());

        appender.stop();
        assertFalse("after stop() appender must not be started", appender.isStarted());
    }

    /** Verify that setName/getName work as defined in AppenderBase. */
    @Test
    public void testSetAndGetName() {
        ListAppender<Object> appender = new ListAppender<>();
        String expectedName = "myListAppender";

        appender.setName(expectedName);
        assertEquals("getName() should return the name set via setName()", expectedName, appender.getName());
    }

    /** A single call to doAppend after the appender has been started must add the element to the list. */
    @Test
    public void testAppendSingleElement() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        String payload = "single-event";
        appender.doAppend(payload);

        assertEquals("list should contain exactly one element", 1, appender.list.size());
        assertEquals("the stored element must be the one appended", payload, appender.list.get(0));
    }

    /** Multiple calls to doAppend must preserve ordering of the events. */
    @Test
    public void testAppendMultipleElementsPreserveOrder() {
        ListAppender<Integer> appender = new ListAppender<>();
        appender.start();

        Integer[] events = {10, 20, 30, 40};
        for (Integer ev : events) {
            appender.doAppend(ev);
        }

        List<Integer> captured = appender.list;
        assertEquals("list size must match number of appended events", events.length, captured.size());

        for (int i = 0; i < events.length; i++) {
            assertEquals("order must be preserved", events[i], captured.get(i));
        }
    }

    /** Appending a null event should result in a null entry in the list (ArrayList permits nulls). */
    @Test
    public void testAppendNullEvent() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        appender.doAppend(null);

        assertEquals("list should contain exactly one element after appending null", 1, appender.list.size());
        assertNull("the stored element must be null", appender.list.get(0));
    }

    /** After the appender has been stopped, further doAppend calls must not modify the list. */
    @Test
    public void testDoAppendIgnoredWhenStopped() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        appender.doAppend("first");
        assertEquals(1, appender.list.size());

        appender.stop();
        assertFalse(appender.isStarted());

        // Attempt to append while stopped
        appender.doAppend("should-be-ignored");

        // The list must remain unchanged
        assertEquals("list size must stay the same after append attempt when stopped", 1, appender.list.size());
        assertEquals("existing element must stay unchanged", "first", appender.list.get(0));
    }

    /** Verify that the ListAppender can be reused: start → append → stop → start → append. */
    @Test
    public void testReuseAfterRestart() {
        ListAppender<String> appender = new ListAppender<>();

        // First lifecycle
        appender.start();
        appender.doAppend("alpha");
        appender.stop();

        // Second lifecycle
        appender.start();
        appender.doAppend("beta");
        appender.stop();

        // Both events must be present in order
        assertEquals("list must contain two elements after two start/stop cycles", 2, appender.list.size());
        assertEquals("first element", "alpha", appender.list.get(0));
        assertEquals("second element", "beta", appender.list.get(1));
    }
}
