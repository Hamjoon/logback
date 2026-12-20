package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link UnsynchronizedAppenderBase}.
 *
 * The tests use only the public API that is visible in the source snippet
 * provided together with the minimal concrete subclasses that are required
 * to instantiate the abstract class.
 */
public class UnsynchronizedAppenderBaseTest {

    /**
     * Simple concrete appender that records every event passed to {@code append}.
     */
    private static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> received = new ArrayList<>();
        boolean throwOnAppend = false;          // causes {@code append} to throw an exception
        boolean recursiveCall = false;           // makes {@code append} call {@code doAppend} again

        @Override
        protected void append(String eventObject) {
            if (throwOnAppend) {
                throw new RuntimeException("forced failure");
            }
            received.add(eventObject);
            if (recursiveCall) {
                // try to append the same event again – the guard must stop recursion
                this.doAppend(eventObject);
            }
        }
    }

    /**
     * Minimal {@link Filter} implementation that returns a pre‑configured {@link FilterReply}.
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

    /* --------------------------------------------------------------------- */
    /*  Basic property handling (name, start/stop, toString)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNameAndToString() {
        RecordingAppender appender = new RecordingAppender();
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // toString must contain the class name and the appender name
        String s = appender.toString();
        assertTrue(s.contains(RecordingAppender.class.getName()));
        assertTrue(s.contains("[myAppender]"));
    }

    @Test
    public void testLifecycleMethods() {
        RecordingAppender appender = new RecordingAppender();

        // initially stopped
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  Guard against re‑entry                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGuardPreventsRecursiveDoAppend() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("recursive");
        appender.start();

        appender.recursiveCall = true; // append will invoke doAppend again
        appender.doAppend("event");

        // The event must be recorded exactly once – the second call is blocked by the guard
        assertEquals(1, appender.received.size());
        assertEquals("event", appender.received.get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  Behaviour when the appender is not started                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendIgnoredWhenNotStarted() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("notStarted");

        // not started -> append must NOT be invoked
        appender.doAppend("shouldBeIgnored");
        assertTrue(appender.received.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Filter chain handling                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendHonorsDenyFilter() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("filterDeny");
        appender.start();

        // a filter that always DENY
        FixedReplyFilter denyFilter = new FixedReplyFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);

        appender.doAppend("event");
        // DENY must stop processing – nothing reaches append()
        assertTrue(appender.received.isEmpty());
    }

    @Test
    public void testDoAppendHonorsNeutralFilter() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("filterNeutral");
        appender.start();

        // a filter that returns NEUTRAL – processing continues
        FixedReplyFilter neutralFilter = new FixedReplyFilter(FilterReply.NEUTRAL);
        appender.addFilter(neutralFilter);

        appender.doAppend("event");
        assertEquals(1, appender.received.size());
        assertEquals("event", appender.received.get(0));
    }

    @Test
    public void testAddClearAndCopyFilters() {
        RecordingAppender appender = new RecordingAppender();

        FixedReplyFilter f1 = new FixedReplyFilter(FilterReply.NEUTRAL);
        FixedReplyFilter f2 = new FixedReplyFilter(FilterReply.DENY);

        // add two filters
        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(f1));
        assertTrue(copy.contains(f2));

        // clear and verify list is empty
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Exception handling during append                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendCatchesAppendException() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("exceptionAppender");
        appender.start();

        // configure the appender to throw an exception from append()
        appender.throwOnAppend = true;

        // the exception must be caught internally – the test should not see it
        appender.doAppend("boom");

        // because the exception was caught, the event is not recorded
        assertTrue(appender.received.isEmpty());

        // after the failure the appender is still usable; turn off the fault and try again
        appender.throwOnAppend = false;
        appender.doAppend("ok");
        assertEquals(1, appender.received.size());
        assertEquals("ok", appender.received.get(0));
    }
}
