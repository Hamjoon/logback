package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class UnsynchronizedAppenderBaseTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete appender used by several tests                         */
    /* --------------------------------------------------------------------- */
    private static class SimpleAppender extends UnsynchronizedAppenderBase<String> {
        int appendCount = 0;
        boolean throwOnAppend = false;
        boolean reenter = false;
        boolean failFirstTime = false;
        boolean firstCall = true;

        @Override
        protected void append(String eventObject) {
            appendCount++;
            if (throwOnAppend) {
                throw new RuntimeException("forced exception");
            }
            if (reenter) {
                // attempt a re‑entry – guard must stop the recursive call
                this.doAppend(eventObject + "-inner");
            }
            if (failFirstTime && firstCall) {
                firstCall = false;
                throw new RuntimeException("first call failure");
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* Simple concrete Filter implementations                                 */
    /* --------------------------------------------------------------------- */
    private static class DenyFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.DENY;
        }
    }

    private static class AcceptFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.ACCEPT;
        }
    }

    private static class NeutralFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Guard (re‑entrancy)                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void guardPreventsReEntry() {
        SimpleAppender appender = new SimpleAppender();
        appender.setName("guardTest");
        appender.reenter = true;
        appender.start();

        appender.doAppend("event");
        // append should have been invoked exactly once – the inner call is blocked
        assertEquals("append must be called once despite re‑entry attempt", 1, appender.appendCount);
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Behaviour when appender is not started                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void doAppendIgnoresEventWhenNotStarted() {
        SimpleAppender appender = new SimpleAppender();
        appender.setName("notStarted");
        // deliberately NOT calling start()
        appender.doAppend("event");
        assertEquals("append must NOT be called when appender is not started", 0, appender.appendCount);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Filter chain – DENY blocks the event                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void filterDeniesEvent() {
        SimpleAppender appender = new SimpleAppender();
        appender.setName("filterDeny");
        appender.start();

        DenyFilter deny = new DenyFilter();
        deny.start();
        appender.addFilter(deny);

        appender.doAppend("event");
        assertEquals("append must NOT be called when filter returns DENY", 0, appender.appendCount);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Filter chain – ACCEPT/NEUTRAL allow the event                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void filterAcceptOrNeutralAllowsEvent() {
        SimpleAppender appender = new SimpleAppender();
        appender.setName("filterAccept");
        appender.start();

        // ACCEPT filter
        AcceptFilter accept = new AcceptFilter();
        accept.start();
        appender.addFilter(accept);
        appender.doAppend("event1");
        assertEquals("append must be called once for ACCEPT filter", 1, appender.appendCount);

        // clear and add NEUTRAL filter
        appender.clearAllFilters();
        NeutralFilter neutral = new NeutralFilter();
        neutral.start();
        appender.addFilter(neutral);
        appender.doAppend("event2");
        assertEquals("append must be called twice (once per event) for NEUTRAL filter", 2, appender.appendCount);
    }

    /* --------------------------------------------------------------------- */
    /* 5.  Exception handling – first failure is reported, subsequent calls */
    /* --------------------------------------------------------------------- */
    @Test
    public void exceptionDuringAppendIsHandledAndSubsequentCallsProceed() {
        SimpleAppender appender = new SimpleAppender();
        appender.setName("exceptionTest");
        appender.failFirstTime = true;
        appender.start();

        // first call – exception is thrown and swallowed inside doAppend
        appender.doAppend("event");
        assertEquals("append should have been attempted once (exception thrown)", 1, appender.appendCount);

        // second call – no exception this time
        appender.doAppend("event");
        assertEquals("append should have been attempted a second time (no exception)", 2, appender.appendCount);
    }

    /* --------------------------------------------------------------------- */
    /* 6.  Basic lifecycle and naming                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void lifecycleAndNamingWorkAsExpected() {
        SimpleAppender appender = new SimpleAppender();
        assertFalse("new appender must not be started", appender.isStarted());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        appender.start();
        assertTrue("appender must be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("appender must be stopped after stop()", appender.isStarted());

        String expectedToString = SimpleAppender.class.getName() + "[myAppender]";
        assertEquals(expectedToString, appender.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 7.  Filter management API (add, clear, list)                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void filterManagementWorks() {
        SimpleAppender appender = new SimpleAppender();
        appender.setName("filterMgmt");
        appender.start();

        AcceptFilter f1 = new AcceptFilter();
        DenyFilter f2 = new DenyFilter();

        f1.start();
        f2.start();

        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size());
        assertTrue(list.contains(f1));
        assertTrue(list.contains(f2));

        // clear and verify
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 8.  Direct invocation of getFilterChainDecision                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void getFilterChainDecisionReflectsAddedFilters() {
        SimpleAppender appender = new SimpleAppender();
        appender.setName("filterDecision");
        appender.start();

        // No filters -> NEUTRAL (the default of FilterAttachableImpl)
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("any"));

        // Add a DENY filter
        DenyFilter deny = new DenyFilter();
        deny.start();
        appender.addFilter(deny);
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("any"));
    }
}
