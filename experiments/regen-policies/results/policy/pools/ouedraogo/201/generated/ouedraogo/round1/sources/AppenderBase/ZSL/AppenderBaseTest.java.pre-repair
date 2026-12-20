package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link AppenderBase}.
 *
 * The tests exercise:
 * <ul>
 *   <li>basic getters / setters and {@code toString()}</li>
 *   <li>life‑cycle start / stop</li>
 *   <li>guard logic that prevents re‑entry</li>
 *   <li>behaviour when the appender is not started (warn status limiting)</li>
 *   <li>filter chain decisions (DENY, NEUTRAL, ACCEPT)</li>
 *   <li>exception handling inside {@code append(...)} (error limiting)</li>
 *   <li>filter management helpers</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete test‑only subclasses
 * of {@link AppenderBase} and {@link Filter} are provided.
 */
public class AppenderBaseTest {

    /**
     * Simple concrete appender used by many tests.
     */
    private static class TestAppender extends AppenderBase<String> {
        final List<String> appended = new ArrayList<>();
        final List<Status> capturedStatuses = new ArrayList<>();
        final List<String> capturedErrors = new ArrayList<>();
        boolean throwOnAppend = false;   // when true, append() throws RuntimeException

        @Override
        protected void append(String eventObject) {
            if (throwOnAppend) {
                throw new RuntimeException("forced failure");
            }
            appended.add(eventObject);
        }

        @Override
        public void addStatus(Status status) {
            capturedStatuses.add(status);
            super.addStatus(status);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            capturedErrors.add(msg);
            super.addError(msg, ex);
        }

        @Override
        public void addError(String msg) {
            capturedErrors.add(msg);
            super.addError(msg);
        }
    }

    /**
     * Appender that tries to call {@code doAppend} from inside {@code append}
     * to verify the guard flag.
     */
    private static class ReentrantAppender extends TestAppender {
        @Override
        protected void append(String eventObject) {
            // first record the event, then attempt a re‑entry
            super.append(eventObject);
            // this call must be ignored because the guard flag is already true
            super.doAppend(eventObject + "-reenter");
        }
    }

    /**
     * Simple filter that always returns the configured reply.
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

    // -------------------------------------------------------------------------
    //  Basic getters / setters and toString()
    // -------------------------------------------------------------------------

    @Test
    public void testNameAndToString() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        String toString = appender.toString();
        assertTrue(toString.contains(TestAppender.class.getName()));
        assertTrue(toString.contains("[myAppender]"));
    }

    // -------------------------------------------------------------------------
    //  Life‑cycle handling
    // -------------------------------------------------------------------------

    @Test
    public void testStartStopLifecycle() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    // -------------------------------------------------------------------------
    //  Guard logic (re‑entry protection)
    // -------------------------------------------------------------------------

    @Test
    public void testGuardPreventsReentry() {
        ReentrantAppender appender = new ReentrantAppender();
        appender.setName("guard");
        appender.start();

        appender.doAppend("event");
        // The original event should be recorded once; the re‑entered call must be ignored.
        assertEquals(1, appender.appended.size());
        assertEquals("event", appender.appended.get(0));
    }

    // -------------------------------------------------------------------------
    //  Not‑started behaviour – limited warn status emission
    // -------------------------------------------------------------------------

    @Test
    public void testDoAppendWhenNotStartedAddsLimitedWarnStatuses() {
        TestAppender appender = new TestAppender();
        appender.setName("notStarted");

        // call doAppend 7 times – only the first ALLOWED_REPEATS (5) should generate a WarnStatus
        for (int i = 0; i < 7; i++) {
            appender.doAppend("msg-" + i);
        }

        // The number of captured WarnStatus objects must be exactly 5
        assertEquals(5, appender.capturedStatuses.size());
        for (Status s : appender.capturedStatuses) {
            assertTrue(s instanceof WarnStatus);
            assertTrue(s.getMessage().contains("Attempted to append to non started appender"));
            assertTrue(s.getMessage().contains("[notStarted]"));
        }
    }

    // -------------------------------------------------------------------------
    //  Filter chain decisions
    // -------------------------------------------------------------------------

    @Test
    public void testFilterDenyPreventsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("filterDeny");
        appender.start();

        FixedReplyFilter denyFilter = new FixedReplyFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);

        appender.doAppend("event");
        assertTrue(appender.appended.isEmpty());

        // verify that the filter is indeed attached
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, filters.size());
        assertSame(denyFilter, filters.get(0));
    }

    @Test
    public void testFilterNeutralAllowsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("filterNeutral");
        appender.start();

        FixedReplyFilter neutralFilter = new FixedReplyFilter(FilterReply.NEUTRAL);
        appender.addFilter(neutralFilter);

        appender.doAppend("event");
        assertEquals(1, appender.appended.size());
        assertEquals("event", appender.appended.get(0));
    }

    @Test
    public void testFilterAcceptAllowsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("filterAccept");
        appender.start();

        FixedReplyFilter acceptFilter = new FixedReplyFilter(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);

        appender.doAppend("event");
        assertEquals(1, appender.appended.size());
        assertEquals("event", appender.appended.get(0));
    }

    // -------------------------------------------------------------------------
    //  Exception handling – limited error emission
    // -------------------------------------------------------------------------

    @Test
    public void testAppendExceptionLimitsErrorLogging() {
        TestAppender appender = new TestAppender();
        appender.setName("exceptionApp");
        appender.start();
        appender.throwOnAppend = true; // force append() to throw

        // invoke doAppend more times than the allowed repeat count
        for (int i = 0; i < 7; i++) {
            appender.doAppend("msg-" + i);
        }

        // Only the first ALLOWED_REPEATS (5) errors should be recorded
        assertEquals(5, appender.capturedErrors.size());
        for (String errMsg : appender.capturedErrors) {
            assertTrue(errMsg.contains("Appender [exceptionApp] failed to append."));
        }
    }

    // -------------------------------------------------------------------------
    //  Filter management helpers (clearAllFilters, getCopyOfAttachedFiltersList)
    // -------------------------------------------------------------------------

    @Test
    public void testClearAllFilters() {
        TestAppender appender = new TestAppender();
        appender.start();

        FixedReplyFilter filter1 = new FixedReplyFilter(FilterReply.DENY);
        FixedReplyFilter filter2 = new FixedReplyFilter(FilterReply.NEUTRAL);
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        assertEquals(2, appender.getCopyOfAttachedFiltersList().size());

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
