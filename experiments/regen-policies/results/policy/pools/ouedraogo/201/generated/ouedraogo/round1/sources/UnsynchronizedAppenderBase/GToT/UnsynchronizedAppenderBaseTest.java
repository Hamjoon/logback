package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link UnsynchronizedAppenderBase}.
 * The tests cover:
 * <ul>
 *   <li>basic getters / setters (name, lifecycle, toString)</li>
 *   <li>normal {@code doAppend} execution</li>
 *   <li>filter chain handling (DENY, ACCEPT, NEUTRAL)</li>
 *   <li>guard re‑entrancy protection</li>
 *   <li>exception handling inside {@code append}</li>
 *   <li>filter management APIs (add, clear, list)</li>
 * </ul>
 */
public class UnsynchronizedAppenderBaseTest {

    /**
     * Simple concrete implementation of {@link UnsynchronizedAppenderBase}
     * that records the events it receives.  It also allows us to
     * trigger special behaviours (exception throwing, re‑entrancy) for
     * edge‑case tests.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        private final List<String> events = new ArrayList<>();
        /** When true {@code append} will throw a RuntimeException. */
        boolean throwException = false;
        /** When true {@code append} will call {@code super.doAppend} again
         *  (used to verify the guard). */
        boolean reenter = false;

        @Override
        protected void append(String eventObject) {
            if (throwException) {
                throw new RuntimeException("forced exception");
            }
            if (reenter) {
                // second call should be blocked by the guard
                super.doAppend(eventObject);
            }
            events.add(eventObject);
        }

        List<String> getEvents() {
            return events;
        }
    }

    /** A trivial filter that always returns the supplied {@link FilterReply}. */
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
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Basic getters / setters                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void nameSetAndGet() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
        assertTrue(appender.toString().contains("myAppender"));
    }

    @Test
    public void lifecycleStartStop() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  doAppend when the appender is not started                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void doAppendIgnoredWhenNotStarted() {
        TestAppender appender = new TestAppender();
        appender.setName("notStarted");
        appender.doAppend("event1");
        // No event should be recorded because the appender is not started.
        assertTrue(appender.getEvents().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Normal operation (started, no filters)                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void doAppendWhenStarted() {
        TestAppender appender = new TestAppender();
        appender.setName("normal");
        appender.start();

        appender.doAppend("eventA");
        assertEquals(1, appender.getEvents().size());
        assertEquals("eventA", appender.getEvents().get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Filter chain handling                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void doAppendDeniedByFilter() {
        TestAppender appender = new TestAppender();
        appender.setName("denyFilter");
        appender.addFilter(new FixedReplyFilter(FilterReply.DENY));
        appender.start();

        appender.doAppend("eventX");
        // DENY should prevent the event from reaching append()
        assertTrue(appender.getEvents().isEmpty());
    }

    @Test
    public void doAppendAcceptedByFilter() {
        TestAppender appender = new TestAppender();
        appender.setName("acceptFilter");
        appender.addFilter(new FixedReplyFilter(FilterReply.ACCEPT));
        appender.start();

        appender.doAppend("eventY");
        // ACCEPT (or NEUTRAL) should allow the event through.
        assertEquals(1, appender.getEvents().size());
        assertEquals("eventY", appender.getEvents().get(0));
    }

    @Test
    public void doAppendNeutralFilterFallsThrough() {
        TestAppender appender = new TestAppender();
        appender.setName("neutralFilter");
        appender.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));
        appender.start();

        appender.doAppend("eventZ");
        assertEquals(1, appender.getEvents().size());
        assertEquals("eventZ", appender.getEvents().get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 5.  Guard re‑entrancy (prevent infinite recursion)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void guardPreventsReEntry() {
        TestAppender appender = new TestAppender();
        appender.setName("reenter");
        appender.reenter = true;          // append() will call super.doAppend()
        appender.start();

        appender.doAppend("once");
        // Only a single event should be recorded; the second call is blocked.
        assertEquals(1, appender.getEvents().size());
        assertEquals("once", appender.getEvents().get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 6.  Exception handling inside append()                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void exceptionInAppendIsCaught() {
        TestAppender appender = new TestAppender();
        appender.setName("exception");
        appender.throwException = true;
        appender.start();

        // The exception must not propagate out of doAppend()
        appender.doAppend("badEvent");
        // No event should be recorded because append threw.
        assertTrue(appender.getEvents().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 7.  Filter management APIs (add, clear, list)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void filterManagementWorks() {
        TestAppender appender = new TestAppender();
        FixedReplyFilter f1 = new FixedReplyFilter(FilterReply.DENY);
        FixedReplyFilter f2 = new FixedReplyFilter(FilterReply.ACCEPT);

        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size());
        assertTrue(list.contains(f1));
        assertTrue(list.contains(f2));

        // After clearing, the chain should be empty.
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // With no filters, event should be appended.
        appender.start();
        appender.doAppend("noFilterEvent");
        assertEquals(1, appender.getEvents().size());
    }

    /* --------------------------------------------------------------------- */
    /* 8.  getFilterChainDecision directly                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void directFilterChainDecision() {
        TestAppender appender = new TestAppender();
        FixedReplyFilter deny = new FixedReplyFilter(FilterReply.DENY);
        FixedReplyFilter accept = new FixedReplyFilter(FilterReply.ACCEPT);
        appender.addFilter(deny);
        appender.addFilter(accept); // first filter decides, second is never reached

        // The decision should be the first filter's reply (DENY)
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("any"));
    }
}
