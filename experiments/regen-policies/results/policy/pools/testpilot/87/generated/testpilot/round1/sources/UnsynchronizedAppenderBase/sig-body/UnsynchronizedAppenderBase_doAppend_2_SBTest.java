package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#doAppend(Object)}.
 */
public class UnsynchronizedAppenderBase_doAppend_2_SBTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /** Simple appender that records whether {@code append} was invoked. */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        boolean appendCalled = false;

        @Override
        protected void append(String eventObject) {
            appendCalled = true;
        }
    }

    /** Filter that always denies the event. */
    private static class DenyFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.DENY;
        }
    }

    /** Filter that always returns NEUTRAL (i.e. does not block). */
    private static class NeutralFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    // -------------------------------------------------------------------------
    // Test
    // -------------------------------------------------------------------------

    @Test
    public void testDoAppend() {
        // -----------------------------------------------------------------
        // Common context with a SimpleStatusManager to capture statuses
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        SimpleStatusManager statusManager = new SimpleStatusManager();
        context.setStatusManager(statusManager);

        // -------------------------------------------------------------
        // 1) Appender not started – should emit a WarnStatus and not call append()
        // -------------------------------------------------------------
        TestAppender notStartedAppender = new TestAppender();
        notStartedAppender.setContext(context);
        // deliberately do NOT start the appender
        notStartedAppender.doAppend("event-1");

        List<?> statusList = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statusList.size());
        assertTrue("Status should be a WarnStatus", statusList.get(0) instanceof WarnStatus);
        assertFalse("append() must not have been called", notStartedAppender.appendCalled);

        // -------------------------------------------------------------
        // 2) Appender started but filter denies – append() must NOT be called
        // -------------------------------------------------------------
        TestAppender denyAppender = new TestAppender();
        denyAppender.setContext(context);
        denyAppender.addFilter(new DenyFilter());
        denyAppender.start(); // sets started = true
        denyAppender.doAppend("event-2");

        assertFalse("append() must not be called when filter returns DENY", denyAppender.appendCalled);

        // -------------------------------------------------------------
        // 3) Appender started and filter is neutral – append() must be called
        // -------------------------------------------------------------
        TestAppender neutralAppender = new TestAppender();
        neutralAppender.setContext(context);
        neutralAppender.addFilter(new NeutralFilter());
        neutralAppender.start();
        neutralAppender.doAppend("event-3");

        assertTrue("append() must be called when filter returns NEUTRAL", neutralAppender.appendCalled);
    }
}
