package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link AppenderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic getters/setters (name, lifecycle, toString)</li>
 *   <li>filter management (add, clear, decision)</li>
 *   <li>doAppend behaviour under various conditions:
 *       <ul>
 *         <li>not started</li>
 *         <li>started with no filters</li>
 *         <li>started with DENY / ACCEPT / NEUTRAL filters</li>
 *         <li>exception handling inside {@code append}</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * A concrete {@code TestAppender} is defined as a static inner class that
 * records received events and can be forced to throw an exception.
 */
public class AppenderBaseTest {

    /**
     * Simple concrete implementation of {@link AppenderBase} that records
     * received events in a list. It can be configured to throw an exception
     * from {@code append} to test error handling.
     */
    private static class TestAppender extends AppenderBase<String> {
        private final List<String> events = new ArrayList<>();
        private boolean failOnAppend = false;

        /** Allows the test to toggle exception throwing. */
        void setFailOnAppend(boolean fail) {
            this.failOnAppend = fail;
        }

        List<String> getEvents() {
            return events;
        }

        @Override
        protected void append(String eventObject) {
            if (failOnAppend) {
                throw new RuntimeException("forced failure");
            }
            events.add(eventObject);
        }
    }

    /**
     * Simple filter implementation that returns a predefined {@link FilterReply}
     * for every event.
     */
    private static class FixedReplyFilter extends Filter<String> {
        private final FilterReply reply;

        FixedReplyFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    @Test
    public void testNameAndToString() {
        TestAppender appender = new TestAppender();
        assertNull(appender.getName());

        appender.setName("MyAppender");
        assertEquals("MyAppender", appender.getName());

        // toString must contain the class name and the appender name
        String s = appender.toString();
        assertTrue(s.contains(TestAppender.class.getName()));
        assertTrue(s.contains("MyAppender"));
    }

    @Test
    public void testLifecycle() {
        TestAppender appender = new TestAppender();

        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testDoAppendWhenNotStarted() {
        TestAppender appender = new TestAppender();
        appender.setName("NotStarted");
        // deliberately do NOT start the appender
        appender.doAppend("event1");

        // No event should be recorded because the appender is not started
        assertTrue(appender.getEvents().isEmpty());
    }

    @Test
    public void testDoAppendWhenStartedNoFilters() {
        TestAppender appender = new TestAppender();
        appender.setName("StartedNoFilters");
        appender.start();

        appender.doAppend("eventA");
        assertEquals(1, appender.getEvents().size());
        assertEquals("eventA", appender.getEvents().get(0));
    }

    @Test
    public void testDoAppendWithDenyFilter() {
        TestAppender appender = new TestAppender();
        appender.setName("DenyFilter");
        appender.addFilter(new FixedReplyFilter(FilterReply.DENY));
        appender.start();

        appender.doAppend("shouldBeIgnored");
        // Event must be ignored because the filter returns DENY
        assertTrue(appender.getEvents().isEmpty());
    }

    @Test
    public void testDoAppendWithAcceptFilter() {
        TestAppender appender = new TestAppender();
        appender.setName("AcceptFilter");
        appender.addFilter(new FixedReplyFilter(FilterReply.ACCEPT));
        appender.start();

        appender.doAppend("acceptedEvent");
        assertEquals(1, appender.getEvents().size());
        assertEquals("acceptedEvent", appender.getEvents().get(0));
    }

    @Test
    public void testDoAppendWithNeutralFilter() {
        TestAppender appender = new TestAppender();
        appender.setName("NeutralFilter");
        appender.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));
        appender.start();

        appender.doAppend("neutralEvent");
        // NEUTRAL means “let the next filter decide”; with a single neutral filter
        // the event should be processed.
        assertEquals(1, appender.getEvents().size());
        assertEquals("neutralEvent", appender.getEvents().get(0));
    }

    @Test
    public void testDoAppendExceptionHandling() {
        TestAppender appender = new TestAppender();
        appender.setName("ExceptionHandling");
        appender.start();

        // Force append() to throw an exception
        appender.setFailOnAppend(true);
        // The exception must be swallowed by doAppend; no test failure should occur
        appender.doAppend("badEvent");
        // No event should be recorded because the append failed
        assertTrue(appender.getEvents().isEmpty());

        // Reset to normal behaviour and verify that subsequent appends work
        appender.setFailOnAppend(false);
        appender.doAppend("goodEvent");
        assertEquals(1, appender.getEvents().size());
        assertEquals("goodEvent", appender.getEvents().get(0));
    }

    @Test
    public void testFilterManagement() {
        TestAppender appender = new TestAppender();

        // Initially there are no filters
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // Add two filters
        FixedReplyFilter filter1 = new FixedReplyFilter(FilterReply.NEUTRAL);
        FixedReplyFilter filter2 = new FixedReplyFilter(FilterReply.DENY);
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, filters.size());
        // The list returned must be a copy – modifying it should not affect the appender
        filters.clear();
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size());

        // Clear all filters and verify the list becomes empty
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testGetFilterChainDecision() {
        TestAppender appender = new TestAppender();
        FixedReplyFilter denyFilter = new FixedReplyFilter(FilterReply.DENY);
        FixedReplyFilter acceptFilter = new FixedReplyFilter(FilterReply.ACCEPT);
        appender.addFilter(denyFilter);
        appender.addFilter(acceptFilter);

        // The first filter decides DENY, so the chain decision must be DENY
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("anyEvent"));
    }
}
