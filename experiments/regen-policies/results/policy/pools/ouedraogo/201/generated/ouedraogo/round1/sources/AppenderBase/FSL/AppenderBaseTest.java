package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class AppenderBaseTest {

    /** A simple concrete AppenderBase that records the last appended event. */
    private static class RecordingAppender extends AppenderBase<String> {
        boolean appended = false;
        String lastEvent = null;

        @Override
        protected void append(String eventObject) {
            appended = true;
            lastEvent = eventObject;
        }
    }

    /** A filter that always returns the supplied reply. */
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

    /** A filter that invokes the appender again from its decide method – used to test the guard. */
    private static class ReentrantFilter extends Filter<String> {
        private final AppenderBase<String> appender;

        ReentrantFilter(AppenderBase<String> appender) {
            this.appender = appender;
        }

        @Override
        public FilterReply decide(String event) {
            // Attempt to re‑enter the same appender – the guard should stop recursion.
            appender.doAppend(event);
            return FilterReply.NEUTRAL;
        }
    }

    /** An appender whose append method throws an exception. */
    private static class ExceptionThrowingAppender extends AppenderBase<String> {
        int appendCalls = 0;

        @Override
        protected void append(String eventObject) {
            appendCalls++;
            throw new RuntimeException("forced");
        }
    }

    @Test
    public void testAppendWhenStarted() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("testAppender");
        appender.start();                     // mark as started
        appender.doAppend("msg");
        assertTrue("append should have been invoked", appender.appended);
        assertEquals("msg", appender.lastEvent);
    }

    @Test
    public void testAppendWhenNotStarted() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("notStarted");
        // deliberately do NOT start the appender
        appender.doAppend("msg");
        assertFalse("append must NOT be invoked when appender is not started", appender.appended);
    }

    @Test
    public void testGuardPreventsReentry() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        // add a filter that tries to call doAppend again
        ReentrantFilter reentrantFilter = new ReentrantFilter(appender);
        reentrantFilter.start();
        appender.addFilter(reentrantFilter);

        // first call – the guard should stop the recursive call from reaching append()
        appender.doAppend("first");
        // append() should be executed exactly once
        assertTrue(appender.appended);
        assertEquals("first", appender.lastEvent);
    }

    @Test
    public void testFilterDenyBlocksAppend() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        FixedReplyFilter deny = new FixedReplyFilter(FilterReply.DENY);
        deny.start();
        appender.addFilter(deny);

        appender.doAppend("event");
        assertFalse("append must be skipped when filter returns DENY", appender.appended);
    }

    @Test
    public void testFilterAcceptAllowsAppend() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        FixedReplyFilter accept = new FixedReplyFilter(FilterReply.ACCEPT);
        accept.start();
        appender.addFilter(accept);

        appender.doAppend("event");
        assertTrue("append must be executed when filter returns ACCEPT", appender.appended);
    }

    @Test
    public void testFilterNeutralAllowsAppend() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        FixedReplyFilter neutral = new FixedReplyFilter(FilterReply.NEUTRAL);
        neutral.start();
        appender.addFilter(neutral);

        appender.doAppend("event");
        assertTrue("append must be executed when filter returns NEUTRAL", appender.appended);
    }

    @Test
    public void testClearAllFilters() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        FixedReplyFilter filter = new FixedReplyFilter(FilterReply.DENY);
        filter.start();
        appender.addFilter(filter);

        List<Filter<String>> beforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, beforeClear.size());

        appender.clearAllFilters();
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue("filter list must be empty after clearAllFilters()", afterClear.isEmpty());
    }

    @Test
    public void testGetCopyOfAttachedFiltersListIsIndependent() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        FixedReplyFilter filter = new FixedReplyFilter(FilterReply.NEUTRAL);
        filter.start();
        appender.addFilter(filter);

        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size());

        // modify the returned list – it must not affect the appender's internal list
        copy.clear();
        List<Filter<String>> afterModification = appender.getCopyOfAttachedFiltersList();
        assertEquals("internal filter list must stay unchanged", 1, afterModification.size());
    }

    @Test
    public void testSetNameAndToString() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("myAppender");
        String str = appender.toString();
        assertTrue(str.contains("AppenderBaseTest$RecordingAppender"));
        assertTrue(str.contains("myAppender"));
    }

    @Test
    public void testExceptionInAppendIsCaughtAndDoesNotPropagate() {
        ExceptionThrowingAppender appender = new ExceptionThrowingAppender();
        appender.start();

        // first call – exception should be swallowed
        appender.doAppend("boom");
        assertEquals(1, appender.appendCalls);

        // second call – still should not throw even though the previous call failed
        appender.doAppend("boom2");
        assertEquals(2, appender.appendCalls);
    }

    @Test
    public void testDoAppendIgnoresReentrancyWhenGuardIsSet() {
        // Create an appender whose append method tries to re‑enter doAppend.
        RecordingAppender appender = new RecordingAppender() {
            @Override
            protected void append(String eventObject) {
                // Re‑enter the same appender – the guard should block the inner call.
                doAppend(eventObject + "-inner");
                super.append(eventObject);
            }
        };
        appender.start();

        appender.doAppend("outer");
        // Only the outer event should be recorded; the inner re‑entry is ignored.
        assertTrue(appender.appended);
        assertEquals("outer", appender.lastEvent);
    }
}
