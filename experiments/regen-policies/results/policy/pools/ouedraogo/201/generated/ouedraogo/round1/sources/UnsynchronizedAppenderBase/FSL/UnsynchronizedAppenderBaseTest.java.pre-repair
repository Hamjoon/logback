package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive tests for {@link UnsynchronizedAppenderBase}.
 */
public class UnsynchronizedAppenderBaseTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete appender used by many tests                           */
    /* --------------------------------------------------------------------- */
    static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper filter implementations                                          */
    /* --------------------------------------------------------------------- */
    static class DenyFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.DENY;
        }
    }

    static class AcceptFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.ACCEPT;
        }
    }

    static class NeutralFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper appender that throws an exception on the first append          */
    /* --------------------------------------------------------------------- */
    static class ExceptionThrowingAppender extends UnsynchronizedAppenderBase<String> {
        int appendCalls = 0;

        @Override
        protected void append(String eventObject) {
            appendCalls++;
            if (appendCalls == 1) {
                throw new RuntimeException("simulated failure");
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper appender that attempts a re‑entrant doAppend call               */
    /* --------------------------------------------------------------------- */
    static class ReentrantAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
            // Attempt to call doAppend again while the guard is still true.
            // This call must be ignored to avoid infinite recursion.
            super.doAppend(eventObject + "-inner");
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic life‑cycle handling                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartStopIsStarted() {
        RecordingAppender app = new RecordingAppender();
        assertFalse(app.isStarted());

        app.start();
        assertTrue(app.isStarted());

        app.stop();
        assertFalse(app.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Name handling and toString                                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testNameGetterSetterAndToString() {
        RecordingAppender app = new RecordingAppender();
        app.setName("myAppender");

        assertEquals("myAppender", app.getName());
        assertEquals(RecordingAppender.class.getName() + "[myAppender]", app.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 3. doAppend is a no‑op when the appender is not started                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoAppendWhenNotStartedDoesNotAppend() {
        RecordingAppender app = new RecordingAppender();
        app.setName("notStartedAppender");
        // app is NOT started
        app.doAppend("event1");
        assertTrue("No events should be recorded when not started", app.events.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 4. Filter chain – DENY prevents the append                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoAppendFilteredOutByDeny() {
        RecordingAppender app = new RecordingAppender();
        app.addFilter(new DenyFilter());
        app.start();

        app.doAppend("filteredEvent");
        assertTrue("Event should be filtered out", app.events.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 5. Filter chain – NEUTRAL allows the append (no later filter)          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoAppendWithNeutralFilter() {
        RecordingAppender app = new RecordingAppender();
        app.addFilter(new NeutralFilter());
        app.start();

        app.doAppend("neutralEvent");
        assertEquals(1, app.events.size());
        assertEquals("neutralEvent", app.events.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 6. Filter chain – ACCEPT short‑circuits but still results in append     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoAppendWithAcceptFilter() {
        RecordingAppender app = new RecordingAppender();
        app.addFilter(new AcceptFilter());
        app.start();

        app.doAppend("acceptedEvent");
        assertEquals(1, app.events.size());
        assertEquals("acceptedEvent", app.events.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 7. clearAllFilters removes previously added filters                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testClearAllFilters() {
        RecordingAppender app = new RecordingAppender();
        app.addFilter(new DenyFilter());
        assertFalse(app.getCopyOfAttachedFiltersList().isEmpty());

        app.clearAllFilters();
        assertTrue("Filter list should be empty after clearAllFilters()", app.getCopyOfAttachedFiltersList().isEmpty());

        // With no filters the default decision is NEUTRAL, therefore the event should be appended.
        app.start();
        app.doAppend("postClearEvent");
        assertEquals(1, app.events.size());
        assertEquals("postClearEvent", app.events.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 8. getFilterChainDecision delegates correctly                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetFilterChainDecision() {
        RecordingAppender app = new RecordingAppender();
        AcceptFilter accept = new AcceptFilter();
        app.addFilter(accept);
        app.start();

        FilterReply decision = app.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    /* --------------------------------------------------------------------- */
    /* 9. Exception handling inside append – errors are caught                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAppendExceptionIsCaught() {
        ExceptionThrowingAppender app = new ExceptionThrowingAppender();
        app.start();

        // First call throws inside append but should be caught by doAppend.
        app.doAppend("first");
        // Second call succeeds.
        app.doAppend("second");

        // No exception should propagate to the test.
        assertEquals(2, app.appendCalls);
    }

    /* --------------------------------------------------------------------- */
    /* 10. Guard prevents re‑entrant calls to doAppend                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGuardPreventsReentrancy() {
        ReentrantAppender app = new ReentrantAppender();
        app.start();

        app.doAppend("outer");
        // Only the outer event should be recorded; inner call is ignored.
        assertEquals(1, app.events.size());
        assertEquals("outer", app.events.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 11. toString reflects class name and appender name                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringFormat() {
        RecordingAppender app = new RecordingAppender();
        app.setName("testAppender");
        String expected = RecordingAppender.class.getName() + "[testAppender]";
        assertEquals(expected, app.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 12. getCopyOfAttachedFiltersList returns a defensive copy              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetCopyOfAttachedFiltersListIsDefensive() {
        RecordingAppender app = new RecordingAppender();
        AcceptFilter filter = new AcceptFilter();
        app.addFilter(filter);
        List<Filter<String>> copy = app.getCopyOfAttachedFiltersList();

        // Modify the returned list should not affect the appender's internal list.
        copy.clear();

        // Internal list should still contain the filter.
        List<Filter<String>> afterClear = app.getCopyOfAttachedFiltersList();
        assertEquals(1, afterClear.size());
        assertSame(filter, afterClear.get(0));
    }
}
