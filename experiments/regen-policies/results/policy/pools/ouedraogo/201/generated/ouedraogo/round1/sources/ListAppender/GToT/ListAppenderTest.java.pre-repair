package ch.qos.logback.core.read;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ListAppenderTest {

    /**
     * Helper filter that always returns NEUTRAL.
     */
    private static class DummyFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Verify the initial state of a freshly created ListAppender.
     */
    @Test
    public void testInitialState() {
        ListAppender<String> appender = new ListAppender<>();
        // list should be empty
        assertTrue(appender.list.isEmpty());
        // appender should not be started
        assertFalse(appender.isStarted());
        // name is null by default
        assertNull(appender.getName());
        // toString must return a non‑null value (default Object implementation is acceptable)
        assertNotNull(appender.toString());
    }

    /**
     * After start() the appender must accept events via doAppend().
     */
    @Test
    public void testStartAndDoAppend() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        assertTrue(appender.isStarted());

        String msg = "first message";
        appender.doAppend(msg);

        List<String> captured = appender.list;
        assertEquals(1, captured.size());
        assertEquals(msg, captured.get(0));
    }

    /**
     * Appending a null event should be recorded (the ListAppender does not guard against null).
     */
    @Test
    public void testDoAppendNullEvent() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        appender.doAppend(null);

        List<String> captured = appender.list;
        assertEquals(1, captured.size());
        assertNull(captured.get(0));
    }

    /**
     * If the appender has not been started, doAppend() must not add the event to the list.
     */
    @Test
    public void testDoAppendWhenNotStarted() {
        ListAppender<String> appender = new ListAppender<>();

        // do not start the appender
        appender.doAppend("should not be captured");

        assertTrue(appender.list.isEmpty());
    }

    /**
     * After stop() the appender must ignore further events.
     */
    @Test
    public void testStopPreventsFurtherAppending() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        appender.doAppend("before stop");
        assertEquals(1, appender.list.size());

        appender.stop();
        assertFalse(appender.isStarted());

        appender.doAppend("after stop");
        // list size must remain unchanged
        assertEquals(1, appender.list.size());
    }

    /**
     * setName() and getName() should work symmetrically.
     */
    @Test
    public void testSetNameGetName() {
        ListAppender<String> appender = new ListAppender<>();
        String name = "myListAppender";
        appender.setName(name);
        assertEquals(name, appender.getName());
    }

    /**
     * Adding a filter should be reflected in the attached filters list.
     */
    @Test
    public void testAddFilterAndRetrieve() {
        ListAppender<String> appender = new ListAppender<>();
        DummyFilter filter = new DummyFilter();

        // initially no filters
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        appender.addFilter(filter);
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, filters.size());
        assertSame(filter, filters.get(0));

        // clear all filters
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /**
     * Adding the same filter instance twice should result in both entries being present
     * (AppenderBase does not deduplicate filters).
     */
    @Test
    public void testAddSameFilterMultipleTimes() {
        ListAppender<String> appender = new ListAppender<>();
        DummyFilter filter = new DummyFilter();

        appender.addFilter(filter);
        appender.addFilter(filter);

        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, filters.size());
        assertSame(filter, filters.get(0));
        assertSame(filter, filters.get(1));
    }

    /**
     * The filter chain decision for a neutral filter should be NEUTRAL.
     */
    @Test
    public void testFilterChainDecisionNeutral() {
        ListAppender<String> appender = new ListAppender<>();
        DummyFilter filter = new DummyFilter();
        appender.addFilter(filter);

        FilterReply decision = appender.getFilterChainDecision("any event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    /**
     * Direct manipulation of the public list field should be reflected in subsequent doAppend calls.
     */
    @Test
    public void testDirectListManipulation() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        // add an element directly
        appender.list.add("directly added");
        assertEquals(1, appender.list.size());

        // now append via the appender API
        appender.doAppend("via doAppend");
        assertEquals(2, appender.list.size());
        assertEquals("directly added", appender.list.get(0));
        assertEquals("via doAppend", appender.list.get(1));
    }
}
