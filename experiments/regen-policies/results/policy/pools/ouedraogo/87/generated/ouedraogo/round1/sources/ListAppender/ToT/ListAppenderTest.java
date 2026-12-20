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
 * Comprehensive JUnit‑4 test suite for {@link ListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>initial state validation</li>
 *   <li>life‑cycle handling (start / stop)</li>
 *   <li>basic append behaviour via {@code doAppend}</li>
 *   <li>handling of {@code null} events</li>
 *   <li>order preservation for multiple events</li>
 *   <li>name getter / setter</li>
 * </ul>
 *
 * No mocking or subclassing of Logback library types is performed – only the
 * public API that is available in the supplied source code is used.
 */
public class ListAppenderTest {

    /** Verify that a freshly created ListAppender is not started and its list is empty. */
    @Test
    public void testInitialState() {
        ListAppender<String> appender = new ListAppender<>();
        assertFalse("Appender should not be started initially", appender.isStarted());
        assertTrue("List should be empty initially", appender.list.isEmpty());
        assertNull("Name should be null initially", appender.getName());
    }

    /** After calling {@code start()}, the appender must be started and able to accept events. */
    @Test
    public void testStartAndAppend() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        assertTrue("Appender must be started after start()", appender.isStarted());

        String event = "first event";
        appender.doAppend(event);

        List<String> captured = appender.list;
        assertEquals("Exactly one event should have been captured", 1, captured.size());
        assertEquals("Captured event must be the one appended", event, captured.get(0));
    }

    /** If {@code doAppend} is invoked while the appender is not started, the event must be ignored. */
    @Test
    public void testAppendWhenNotStartedIsIgnored() {
        ListAppender<String> appender = new ListAppender<>();

        // deliberately do NOT start the appender
        appender.doAppend("ignored event");

        assertTrue("List must stay empty when appender is not started", appender.list.isEmpty());
    }

    /** After {@code stop()}, further events must be ignored even if the appender was previously started. */
    @Test
    public void testStopPreventsFurtherAppending() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        appender.doAppend("before stop");
        appender.stop();

        assertFalse("Appender must report not started after stop()", appender.isStarted());

        appender.doAppend("after stop");
        List<String> captured = appender.list;
        assertEquals("Only the event before stop should be present", 1, captured.size());
        assertEquals("Event before stop must be retained", "before stop", captured.get(0));
    }

    /** The name property should be settable and retrievable. */
    @Test
    public void testSetNameGetName() {
        ListAppender<String> appender = new ListAppender<>();
        String name = "myListAppender";
        appender.setName(name);
        assertEquals("Getter must return the name set via setter", name, appender.getName());
    }

    /** Multiple events appended in order must be stored preserving insertion order. */
    @Test
    public void testMultipleAppendsPreserveOrder() {
        ListAppender<Integer> appender = new ListAppender<>();
        appender.start();

        Integer[] events = {10, 20, 30, 40, 50};
        for (Integer e : events) {
            appender.doAppend(e);
        }

        List<Integer> captured = appender.list;
        assertEquals("All events must be captured", events.length, captured.size());

        for (int i = 0; i < events.length; i++) {
            assertEquals("Event order must be preserved", events[i], captured.get(i));
        }
    }

    /** Appending a {@code null} event should be allowed and result in a {@code null} entry in the list. */
    @Test
    public void testAppendNullEvent() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        appender.doAppend(null);

        List<String> captured = appender.list;
        assertEquals("One entry must be present after appending null", 1, captured.size());
        assertNull("The stored entry must be null", captured.get(0));
    }

    /**
     * Verify that the {@code toString()} implementation (inherited from {@link AppenderBase})
     * does not throw and returns a non‑null string after the appender is started.
     * The exact format is not asserted because it is implementation‑specific.
     */
    @Test
    public void testToStringDoesNotThrow() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        String description = appender.toString();
        assertNotNull("toString() must return a non‑null value", description);
    }

    /**
     * Ensure that filter handling methods are present and functional at a superficial level.
     * Adding and clearing filters should not affect the basic list‑capture behaviour.
     *
     * Note: We do not provide a concrete {@link Filter} implementation because its API
     * is not part of the supplied signatures. The test merely verifies that the
     * methods can be called without throwing.
     */
    @Test
    public void testFilterAttachmentMethodsDoNotBreakAppender() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        // The library permits adding a null filter; we simply call the method to verify it accepts the call.
        appender.addFilter(null);
        assertTrue("Filter list should be empty after adding a null filter", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Clear filters (no‑op in this case) – must not throw.
        appender.clearAllFilters();
        assertTrue("Filter list should still be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Normal append must still work.
        appender.doAppend("event after filter ops");
        assertEquals("One event must have been captured", 1, appender.list.size());
    }
}
