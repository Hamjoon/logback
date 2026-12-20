package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NOPAppenderTest {

    /** 
     * 1. List of public methods (inherited) of NOPAppender<E>:
     * <pre>
     *   String getName()
     *   void setName(String name)
     *   void start()
     *   void stop()
     *   boolean isStarted()
     *   void doAppend(E eventObject) throws LogbackException
     *   String toString()
     *   void addFilter(Filter<E> newFilter)
     *   void clearAllFilters()
     *   List<Filter<E>> getCopyOfAttachedFiltersList()
     *   FilterReply getFilterChainDecision(E event)
     * </pre>
     */

    /** A very small concrete Filter implementation used in tests. */
    private static class AlwaysNeutralFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testLifecycle_startStop_isStarted() {
        NOPAppender<String> appender = new NOPAppender<>();

        // initially not started
        assertFalse(appender.isStarted());

        // start – should become started
        appender.start();
        assertTrue(appender.isStarted());

        // start again – should stay started and not throw
        appender.start();
        assertTrue(appender.isStarted());

        // stop – should become not started
        appender.stop();
        assertFalse(appender.isStarted());

        // stop again – should stay not started and not throw
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testName_setAndGet() {
        NOPAppender<String> appender = new NOPAppender<>();

        // default name is null
        assertNull(appender.getName());

        // set a regular name
        String name = "myNOP";
        appender.setName(name);
        assertEquals(name, appender.getName());

        // set name to null – allowed by AppenderBase, should result in null again
        appender.setName(null);
        assertNull(appender.getName());
    }

    @Test
    public void testToString_containsNameWhenSet() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.setName("testAppender");
        String s = appender.toString();
        // The exact format is not defined, but the name should appear somewhere.
        assertThat(s, containsString("testAppender"));
    }

    @Test
    public void testDoAppend_whenStarted() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();
        assertTrue(appender.isStarted());

        // Normal event – should not throw and do nothing
        appender.doAppend("some event");

        // Null event – also should not throw
        appender.doAppend(null);
    }

    @Test
    public void testDoAppend_whenNotStarted() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertFalse(appender.isStarted());

        // According to AppenderBase contract, doAppend should simply return when not started.
        // The test ensures no exception is thrown.
        appender.doAppend("event while stopped");
        appender.doAppend(null);
    }

    @Test
    public void testFilterManagement_addClearAndRetrieve() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();

        // initially no filters
        List<Filter<String>> initial = appender.getCopyOfAttachedFiltersList();
        assertNotNull(initial);
        assertTrue(initial.isEmpty());

        // add a filter
        AlwaysNeutralFilter filter = new AlwaysNeutralFilter();
        appender.addFilter(filter);

        List<Filter<String>> afterAdd = appender.getCopyOfAttachedFiltersList();
        assertThat(afterAdd, hasSize(1));
        assertSame(filter, afterAdd.get(0));

        // decision should be NEUTRAL (filter chain is evaluated)
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("any event"));

        // clear filters
        appender.clearAllFilters();
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty());

        // after clearing, decision should be NEUTRAL because there are no filters
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("any event"));
    }

    @Test
    public void testMultipleStartsAndStopsDoNotAffectState() {
        NOPAppender<String> appender = new NOPAppender<>();

        // rapid start/stop sequence
        for (int i = 0; i < 5; i++) {
            appender.start();
            assertTrue(appender.isStarted());
            appender.stop();
            assertFalse(appender.isStarted());
        }
    }

    @Test
    public void testSetNameAfterStart() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();
        assertTrue(appender.isStarted());

        String newName = "postStartName";
        appender.setName(newName);
        assertEquals(newName, appender.getName());

        // toString should reflect the new name as well
        assertThat(appender.toString(), containsString(newName));
    }
}
