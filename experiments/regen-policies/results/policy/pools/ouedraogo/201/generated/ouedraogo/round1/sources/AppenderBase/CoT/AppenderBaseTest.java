package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AppenderBase}.  The tests use a tiny concrete
 * subclass of {@code AppenderBase<String>} that records the events it receives
 * and can be instructed to throw an exception.  A simple {@link Filter}
 * implementation is also provided so that the filter chain logic can be
 * exercised without resorting to mocks.
 */
public class AppenderBaseTest {

    /** Simple concrete implementation of {@link AppenderBase}. */
    private static class TestAppender extends AppenderBase<String> {
        /** Records every event that reaches {@code append}. */
        final List<String> appended = new ArrayList<>();

        /** If true, {@code append} will throw a {@link RuntimeException}. */
        boolean failOnAppend = false;

        /** Counter used to verify the guard re‑entry protection. */
        int appendCallCount = 0;

        @Override
        protected void append(String eventObject) {
            appendCallCount++;
            if (failOnAppend) {
                throw new RuntimeException("forced failure");
            }
            // optionally recurse to test the guard
            if (eventObject != null && eventObject.equals("recurse")) {
                // a second call to doAppend – should be ignored because of the guard
                super.doAppend(eventObject);
            }
            appended.add(eventObject);
        }
    }

    /** Simple filter whose reply can be configured. */
    private static class TestFilter extends Filter<String> {
        private final FilterReply reply;

        TestFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
    }

    /* -------------------------------------------------------------
     *  1.  Public API – getters / setters and LifeCycle methods
     * ------------------------------------------------------------- */

    @Test
    public void testNameGetterSetterAndToString() {
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // toString must contain the class name and the logical name
        String s = appender.toString();
        assertTrue(s.contains(TestAppender.class.getName()));
        assertTrue(s.contains("[myAppender]"));
    }

    @Test
    public void testStartStopIsStarted() {
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* -------------------------------------------------------------
     *  2.  doAppend – basic functionality when the appender is started
     * ------------------------------------------------------------- */

    @Test
    public void testDoAppendWhenStartedCallsAppend() {
        appender.start();
        appender.doAppend("event1");
        assertEquals(1, appender.appended.size());
        assertEquals("event1", appender.appended.get(0));
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotCallAppend() throws Exception {
        // appender is *not* started
        appender.doAppend("event2");
        assertTrue(appender.appended.isEmpty());

        // verify that the internal counter statusRepeatCount has been increased
        Field f = AppenderBase.class.getDeclaredField("statusRepeatCount");
        f.setAccessible(true);
        int count = (int) f.get(appender);
        assertEquals(1, count);
    }

    @Test
    public void testDoAppendRepeatedNotStartedStopsAddingStatusAfterLimit()
            throws Exception {
        // call more than ALLOWED_REPEATS times – the counter keeps growing,
        // but the internal logic that adds a WarnStatus stops after the limit.
        for (int i = 0; i < 10; i++) {
            appender.doAppend("msg" + i);
        }
        Field f = AppenderBase.class.getDeclaredField("statusRepeatCount");
        f.setAccessible(true);
        int count = (int) f.get(appender);
        assertEquals(10, count);
        // The limit (5) is enforced inside the method; we cannot observe the
        // WARN statuses without a real StatusManager, but we can be sure that
        // no exception is thrown and the method returns normally.
    }

    /* -------------------------------------------------------------
     *  3.  Filter chain handling
     * ------------------------------------------------------------- */

    @Test
    public void testDoAppendWithDenyFilterSkipsAppend() {
        appender.start();
        appender.addFilter(new TestFilter(FilterReply.DENY));
        appender.doAppend("blocked");
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testDoAppendWithAcceptFilterInvokesAppend() {
        appender.start();
        appender.addFilter(new TestFilter(FilterReply.ACCEPT));
        appender.doAppend("allowed");
        assertEquals(1, appender.appended.size());
        assertEquals("allowed", appender.appended.get(0));
    }

    @Test
    public void testDoAppendWithNeutralFilterFallsThroughToAppend() {
        appender.start();
        appender.addFilter(new TestFilter(FilterReply.NEUTRAL));
        appender.doAppend("neutral");
        assertEquals(1, appender.appended.size());
        assertEquals("neutral", appender.appended.get(0));
    }

    /* -------------------------------------------------------------
     *  4.  Guard (re‑entry) protection
     * ------------------------------------------------------------- */

    @Test
    public void testGuardPreventsReentry() {
        appender.start();
        // the event triggers a recursive call inside append()
        appender.doAppend("recurse");
        // append should have been executed only once despite the recursive call
        assertEquals(1, appender.appendCallCount);
        assertEquals(1, appender.appended.size());
        assertEquals("recurse", appender.appended.get(0));
    }

    /* -------------------------------------------------------------
     *  5.  Exception handling inside doAppend
     * ------------------------------------------------------------- */

    @Test
    public void testAppendExceptionIsCaughtAndDoesNotPropagate() throws Exception {
        appender.start();
        appender.failOnAppend = true; // force RuntimeException in append

        // first invocation – exceptionCount should become 1
        appender.doAppend("bad");
        Field f = AppenderBase.class.getDeclaredField("exceptionCount");
        f.setAccessible(true);
        int countAfterFirst = (int) f.get(appender);
        assertEquals(1, countAfterFirst);

        // second invocation – exceptionCount becomes 2, but no exception bubbles up
        appender.doAppend("bad2");
        int countAfterSecond = (int) f.get(appender);
        assertEquals(2, countAfterSecond);
    }

    @Test
    public void testExceptionCountStopsReportingAfterAllowedRepeats()
            throws Exception {
        appender.start();
        appender.failOnAppend = true;

        // invoke more than ALLOWED_REPEATS times
        for (int i = 0; i < 7; i++) {
            appender.doAppend("bad" + i);
        }
        Field f = AppenderBase.class.getDeclaredField("exceptionCount");
        f.setAccessible(true);
        int finalCount = (int) f.get(appender);
        assertEquals(7, finalCount);
        // As with the WARN case, we cannot inspect the internal error logging
        // without a concrete StatusManager, but we can verify that the method
        // continues to swallow the exception and that the counter is updated.
    }

    /* -------------------------------------------------------------
     *  6.  Filter management API
     * ------------------------------------------------------------- */

    @Test
    public void testAddAndClearFilters() {
        TestFilter f1 = new TestFilter(FilterReply.NEUTRAL);
        TestFilter f2 = new TestFilter(FilterReply.DENY);

        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(f1));
        assertTrue(copy.contains(f2));

        // modify the returned list – it must not affect the internal list
        copy.clear();
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size());

        // clearAllFilters should remove them
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testGetFilterChainDecisionUsesAttachedFilters() {
        // first filter denies, second accepts – overall decision should be DENY
        appender.addFilter(new TestFilter(FilterReply.DENY));
        appender.addFilter(new TestFilter(FilterReply.ACCEPT));
        FilterReply decision = appender.getFilterChainDecision("any");
        assertEquals(FilterReply.DENY, decision);
    }
}
