package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link UnsynchronizedAppenderBase}.
 *
 * <p>All tests are written without any external mocking framework – concrete
 * subclasses are created for the abstract {@code UnsynchronizedAppenderBase}
 * and {@code Filter} types in order to observe the internal behaviour
 * (event delivery, guard handling, filter processing, and error handling).</p>
 */
public class UnsynchronizedAppenderBaseTest {

    /**
     * Simple concrete appender that records received events.
     */
    private static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> received = new ArrayList<>();
        boolean throwOnAppend = false;          // used to trigger an exception
        boolean reenter = false;                // used to trigger re‑entry

        @Override
        protected void append(String eventObject) {
            if (throwOnAppend) {
                throw new RuntimeException("forced failure");
            }
            received.add(eventObject);
            if (reenter) {
                // Attempt to re‑enter doAppend while the guard is set.
                // The second call must be ignored.
                this.doAppend(eventObject + "-reenter");
            }
        }
    }

    /**
     * Concrete filter that returns a pre‑configured {@link FilterReply}.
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
    /*  Basic getters / setters / lifecycle                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNameGetterSetterAndToString() {
        RecordingAppender appender = new RecordingAppender();
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // toString must contain the class name and the logical name
        String s = appender.toString();
        assertTrue(s.contains(RecordingAppender.class.getName()));
        assertTrue(s.contains("[myAppender]"));
    }

    @Test
    public void testStartStopAndIsStarted() {
        RecordingAppender appender = new RecordingAppender();

        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  Filter handling                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddClearAndCopyFilters() {
        RecordingAppender appender = new RecordingAppender();

        FixedReplyFilter f1 = new FixedReplyFilter(FilterReply.ACCEPT);
        FixedReplyFilter f2 = new FixedReplyFilter(FilterReply.DENY);

        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertSame(f1, copy.get(0));
        assertSame(f2, copy.get(1));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testFilterChainDecision() {
        RecordingAppender appender = new RecordingAppender();

        FixedReplyFilter accept = new FixedReplyFilter(FilterReply.ACCEPT);
        FixedReplyFilter deny   = new FixedReplyFilter(FilterReply.DENY);
        FixedReplyFilter neutral = new FixedReplyFilter(FilterReply.NEUTRAL);

        appender.addFilter(accept);
        assertEquals(FilterReply.ACCEPT, appender.getFilterChainDecision("event1"));

        appender.clearAllFilters();
        appender.addFilter(deny);
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("event2"));

        appender.clearAllFilters();
        appender.addFilter(neutral);
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("event3"));
    }

    /* --------------------------------------------------------------------- */
    /*  doAppend – normal flow                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendWhenStartedAndNoFilters() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        appender.doAppend("msg1");
        appender.doAppend("msg2");

        assertEquals(2, appender.received.size());
        assertEquals("msg1", appender.received.get(0));
        assertEquals("msg2", appender.received.get(1));
    }

    @Test
    public void testDoAppendRespectsFilterDeny() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        // DENY filter should prevent the event from reaching append()
        appender.addFilter(new FixedReplyFilter(FilterReply.DENY));
        appender.doAppend("blocked");

        assertTrue(appender.received.isEmpty());
    }

    @Test
    public void testDoAppendRespectsFilterAcceptAndNeutral() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        // First filter returns NEUTRAL, second returns ACCEPT – event should be appended.
        appender.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));
        appender.addFilter(new FixedReplyFilter(FilterReply.ACCEPT));

        appender.doAppend("allowed");
        assertEquals(1, appender.received.size());
        assertEquals("allowed", appender.received.get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  Guard (re‑entrancy)                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGuardPreventsReentry() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();
        appender.reenter = true;   // cause append() to call doAppend again

        appender.doAppend("first");

        // The inner call should be ignored, therefore only one event is recorded.
        assertEquals(1, appender.received.size());
        assertEquals("first", appender.received.get(0));
    }

    @Test
    public void testGuardIsResetEvenWhenExceptionIsThrown() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();
        appender.throwOnAppend = true;

        // First call throws; guard must be cleared so a second call can proceed.
        try {
            appender.doAppend("boom");
        } catch (Exception ignored) {
        }
        // second call – we switch off the exception to verify that append is now reachable
        appender.throwOnAppend = false;
        appender.doAppend("next");

        assertEquals(1, appender.received.size());
        assertEquals("next", appender.received.get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  Behaviour when the appender is not started                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendWhenNotStartedDoesNotInvokeAppend() {
        RecordingAppender appender = new RecordingAppender(); // not started
        appender.doAppend("ignored");

        assertTrue(appender.received.isEmpty());
    }

    @Test
    public void testDoAppendStatusRepeatLimit() {
        RecordingAppender appender = new RecordingAppender(); // not started
        // call more than ALLOWED_REPEATS (3) times; we only verify that no exception occurs.
        for (int i = 0; i < 5; i++) {
            appender.doAppend("msg" + i);
        }
        // still no events should have been recorded.
        assertTrue(appender.received.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Exception handling inside append()                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendExceptionCounting() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();
        appender.throwOnAppend = true;

        // Trigger the exception several times – the internal counter limits error reporting.
        for (int i = 0; i < 5; i++) {
            appender.doAppend("bad" + i);
        }
        // No events should be recorded because every call threw.
        assertTrue(appender.received.isEmpty());
        // The test ensures that subsequent calls still execute (guard cleared) – no
        // uncaught exception should propagate.
    }
}
