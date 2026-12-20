package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import org.junit.Before;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link ListAppender}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>initial state of a newly created appender</li>
 *   <li>lifecycle methods (start, stop, isStarted)</li>
 *   <li>name handling (setName / getName)</li>
 *   <li>the core {@code doAppend} / {@code append} contract</li>
 *   <li>filter attachment API (addFilter, clearAllFilters, getCopyOfAttachedFiltersList)</li>
 *   <li>behavior when a {@code null} event is appended</li>
 * </ul>
 * </p>
 */
public class ListAppenderTest {

    private ListAppender<String> appender;

    @Before
    public void setUp() {
        appender = new ListAppender<>();
    }

    /** A freshly constructed ListAppender must have an empty list and be stopped. */
    @Test
    public void testInitialState() {
        assertNotNull("list field must be instantiated", appender.list);
        assertTrue("list must be empty initially", appender.list.isEmpty());
        assertFalse("appender must not be started before start()", appender.isStarted());
        assertNull("name should be null before being set", appender.getName());
    }

    /** After {@code start()}, the appender reports {@code isStarted()==true}. */
    @Test
    public void testStart() {
        appender.start();
        assertTrue("appender should be started after start()", appender.isStarted());
    }

    /** After {@code stop()}, the appender reports {@code isStarted()==false}. */
    @Test
    public void testStop() {
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse("appender should be stopped after stop()", appender.isStarted());
    }

    /** Setting and retrieving the appender name works as defined in {@link AppenderBase}. */
    @Test
    public void testNameHandling() {
        String name = "myListAppender";
        appender.setName(name);
        assertEquals("getName() must return the name set via setName()", name, appender.getName());
    }

    /** A started appender records events in the internal list in the order they are appended. */
    @Test
    public void testAppendWhenStarted() {
        appender.start();
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        assertThat(appender.list, contains("first", "second", "third"));
    }

    /** Appending a {@code null} event should be recorded (the list may contain null). */
    @Test
    public void testAppendNullEvent() {
        appender.start();
        appender.doAppend(null);
        assertEquals("list size must be 1 after appending null", 1, appender.list.size());
        assertNull("the stored element must be null", appender.list.get(0));
    }

    /**
     * When the appender is stopped, {@code doAppend} must ignore the event.
     * This mirrors the behaviour of {@link AppenderBase#doAppend(Object)} in the
     * official Logback implementation.
     */
    @Test
    public void testAppendWhenStoppedIsIgnored() {
        appender.start();
        appender.doAppend("willBeAdded");
        assertEquals(1, appender.list.size());

        appender.stop(); // now the appender is not started
        appender.doAppend("shouldBeIgnored");
        assertEquals("list size must remain unchanged after appending while stopped",
                1, appender.list.size());
    }

    /** Filter attachment API must correctly store and clear filters. */
    @Test
    public void testFilterAttachment() {
        // create a mock filter – no behaviour is required for this test
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = Mockito.mock(Filter.class);
        Mockito.when(mockFilter.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);

        // initially there are no filters
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // add a filter and verify it appears in the copy
        appender.addFilter(mockFilter);
        assertThat(appender.getCopyOfAttachedFiltersList(), hasSize(1));
        assertSame("the stored filter must be the one we added", mockFilter,
                appender.getCopyOfAttachedFiltersList().get(0));

        // clear filters and verify the list is empty again
        appender.clearAllFilters();
        assertTrue("filters must be cleared after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /** The default filter chain decision for an event with no filters attached is {@link FilterReply#NEUTRAL}. */
    @Test
    public void testDefaultFilterChainDecision() {
        appender.start(); // start is required for getFilterChainDecision to work in real implementation
        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertEquals("When no filters are attached the decision must be NEUTRAL",
                FilterReply.NEUTRAL, decision);
    }

    /** Verify that {@code toString()} does not throw and contains the class name. */
    @Test
    public void testToStringImplementation() {
        String description = appender.toString();
        assertNotNull("toString() must not return null", description);
        assertThat(description, containsString("ListAppender"));
    }
}
