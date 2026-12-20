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
     * Helper method to create a fresh NOPAppender for the given generic type.
     */
    private NOPAppender<String> newAppender() {
        return new NOPAppender<>();
    }

    /* --------------------------------------------------------------------- *
     *  getName() / setName()                                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetName() {
        NOPAppender<String> appender = newAppender();

        // default name should be null
        assertNull(appender.getName());

        String expectedName = "my-nop-appender";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName());

        // changing the name again should work
        String newName = "another-name";
        appender.setName(newName);
        assertEquals(newName, appender.getName());
    }

    /* --------------------------------------------------------------------- *
     *  start() / stop() / isStarted()                                      *
     * --------------------------------------------------------------------- */

    @Test
    public void testLifecycleMethods() {
        NOPAppender<String> appender = newAppender();

        // initially not started
        assertFalse(appender.isStarted());

        // start → should be started
        appender.start();
        assertTrue(appender.isStarted());

        // start again – should stay started (idempotent)
        appender.start();
        assertTrue(appender.isStarted());

        // stop → should be stopped
        appender.stop();
        assertFalse(appender.isStarted());

        // stop again – should stay stopped (idempotent)
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  doAppend(E) – normal use                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void testDoAppendDoesNotThrowWhenStarted() {
        NOPAppender<String> appender = newAppender();
        appender.start();                     // start the appender – required by AppenderBase
        assertTrue(appender.isStarted());

        // The NOPAppender's append method is empty; doAppend must simply return
        // without throwing any exception, even if the event is null.
        appender.doAppend("any event");
        appender.doAppend(null);
    }

    @Test
    public void testDoAppendDoesNotThrowWhenNotStarted() {
        NOPAppender<String> appender = newAppender();

        // According to AppenderBase implementation, doAppend should silently ignore
        // events when the appender is not started. We only verify that no exception
        // bubbles up.
        appender.doAppend("event while stopped");
    }

    /* --------------------------------------------------------------------- *
     *  toString() – must return a non‑null, informative representation     *
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringProvidesMeaningfulInfo() {
        NOPAppender<String> appender = newAppender();
        appender.setName("testAppender");
        String description = appender.toString();

        assertNotNull(description);
        // The default toString of AppenderBase includes the class name and the
        // appender name (if any). We check that both appear.
        assertThat(description, allOf(containsString(NOPAppender.class.getSimpleName()),
                                      containsString("testAppender")));
    }

    /* --------------------------------------------------------------------- *
     *  Filter handling – addFilter, clearAllFilters, getCopyOfAttachedFiltersList *
     * --------------------------------------------------------------------- */

    /**
     * Minimal concrete Filter implementation that always returns NEUTRAL.
     */
    private static class NeutralFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testFilterManagement() {
        NOPAppender<String> appender = newAppender();

        // Initially there are no filters attached
        List<Filter<String>> initialFilters = appender.getCopyOfAttachedFiltersList();
        assertNotNull(initialFilters);
        assertTrue(initialFilters.isEmpty());

        // Add a filter and verify it appears in the copy
        Filter<String> filter = new NeutralFilter();
        appender.addFilter(filter);
        List<Filter<String>> afterAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, afterAdd.size());
        assertSame(filter, afterAdd.get(0));

        // Adding a second filter
        Filter<String> secondFilter = new NeutralFilter();
        appender.addFilter(secondFilter);
        List<Filter<String>> afterSecondAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, afterSecondAdd.size());
        assertTrue(afterSecondAdd.contains(filter));
        assertTrue(afterSecondAdd.contains(secondFilter));

        // Clear all filters and verify the list is empty again
        appender.clearAllFilters();
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty());
    }

    @Test
    public void testFilterChainDecisionUsesAttachedFilters() {
        NOPAppender<String> appender = newAppender();

        // A filter that always DENY
        Filter<String> denyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(denyFilter);

        // The filter chain decision should be DENY for any event
        FilterReply decision = appender.getFilterChainDecision("some event");
        assertEquals(FilterReply.DENY, decision);
    }
}
