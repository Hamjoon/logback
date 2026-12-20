package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.StatusPrinter;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#doAppend(Object)}.
 */
public class UnsynchronizedAppenderBase_doAppend_2_SBTest {

    /**
     * A minimal concrete appender that records whether {@code append} was invoked
     * and optionally throws an exception for a specific event.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        boolean appended = false;
        String lastEvent = null;
        RuntimeException exceptionToThrow = null;

        @Override
        protected void append(String eventObject) {
            appended = true;
            lastEvent = eventObject;
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
        }
    }

    /**
     * A filter that always returns the supplied {@link FilterReply}.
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

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Test
    public void testDoAppend() {
        // --------------------------------------------------------------------
        // 1. Not‑started appender – should not invoke append and should log a WarnStatus
        // --------------------------------------------------------------------
        TestAppender notStarted = new TestAppender();
        notStarted.setContext(new ContextBase());
        notStarted.doAppend("event1");
        assertFalse("append must not be called when appender is not started", notStarted.appended);
        List<Status> notStartedStatuses = notStarted.getStatusManager().getCopyOfStatusList();
        assertThat(notStartedStatuses, hasItem(instanceOf(WarnStatus.class)));
        assertThat(notStartedStatuses.get(0).getMessage(),
                containsString("Attempted to append to non started appender"));

        // --------------------------------------------------------------------
        // 2. Started appender with a DENY filter – append must be skipped
        // --------------------------------------------------------------------
        TestAppender denyFilterAppender = new TestAppender();
        denyFilterAppender.setContext(new ContextBase());
        denyFilterAppender.addFilter(new FixedReplyFilter(FilterReply.DENY));
        denyFilterAppender.start();
        denyFilterAppender.doAppend("event2");
        assertFalse("append must be skipped when filter returns DENY", denyFilterAppender.appended);
        // No new status should be added for the denied event
        List<Status> denyStatuses = denyFilterAppender.getStatusManager().getCopyOfStatusList();
        assertThat(denyStatuses, not(hasItem(instanceOf(ErrorStatus.class))));

        // --------------------------------------------------------------------
        // 3. Started appender with an ACCEPT filter – append must be executed
        // --------------------------------------------------------------------
        TestAppender acceptAppender = new TestAppender();
        acceptAppender.setContext(new ContextBase());
        acceptAppender.addFilter(new FixedReplyFilter(FilterReply.ACCEPT));
        acceptAppender.start();
        acceptAppender.doAppend("event3");
        assertTrue("append must be called when filter accepts", acceptAppender.appended);
        assertEquals("event3", acceptAppender.lastEvent);

        // --------------------------------------------------------------------
        // 4. Started appender where append throws – an ErrorStatus must be recorded
        // --------------------------------------------------------------------
        TestAppender exceptionAppender = new TestAppender();
        exceptionAppender.setContext(new ContextBase());
        exceptionAppender.setName("exceptionAppender");
        exceptionAppender.start();
        exceptionAppender.exceptionToThrow = new RuntimeException("simulated failure");
        exceptionAppender.doAppend("event4");
        // append was attempted (so flag becomes true before exception)
        assertTrue("append should have been entered before exception", exceptionAppender.appended);
        List<Status> exceptionStatuses = exceptionAppender.getStatusManager().getCopyOfStatusList();
        assertThat(exceptionStatuses, hasItem(instanceOf(ErrorStatus.class)));
        // the error message must contain the appender name and the failure hint
        assertThat(exceptionStatuses.get(0).getMessage(),
                allOf(containsString("failed to append"), containsString(exceptionAppender.getName())));
    }
}
