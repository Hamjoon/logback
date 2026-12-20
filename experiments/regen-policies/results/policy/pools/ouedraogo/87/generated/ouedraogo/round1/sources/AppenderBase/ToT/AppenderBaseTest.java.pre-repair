package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderBaseTest {

    /** --------------------------------------------------------------------
     *  Helper concrete appender used in the tests.
     * -------------------------------------------------------------------- */
    private static class StringAppender extends AppenderBase<String> {
        private final List<String> received = new ArrayList<>();
        private RuntimeException toThrow = null;               // optional exception from append()
        private boolean callDoAppendInsideAppend = false;      // trigger recursive call

        @Override
        protected void append(String eventObject) {
            if (toThrow != null) {
                throw toThrow;
            }
            received.add(eventObject);
            if (callDoAppendInsideAppend) {
                // this call must be ignored because of the guard
                super.doAppend(eventObject + "-reentered");
            }
        }

        /** expose the internal list for assertions */
        List<String> getReceived() {
            return received;
        }

        /** configure an exception that will be thrown from append() */
        void setException(RuntimeException e) {
            this.toThrow = e;
        }

        /** enable a recursive doAppend() call from within append() */
        void enableRecursiveCall() {
            this.callDoAppendInsideAppend = true;
        }
    }

    /** --------------------------------------------------------------------
     *  Simple filter whose decision can be set programmatically.
     * -------------------------------------------------------------------- */
    private static class DecisionFilter extends Filter<String> {
        private FilterReply reply = FilterReply.NEUTRAL;

        DecisionFilter(FilterReply reply) {
            this.reply = reply;
        }

        void setReply(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    /** --------------------------------------------------------------------
     *  Reflection helper to read private int fields (statusRepeatCount,
     *  exceptionCount, guard etc.) from AppenderBase.
     * -------------------------------------------------------------------- */
    private static int getPrivateInt(AppenderBase<?> appender, String fieldName) throws Exception {
        Field f = AppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(appender);
    }

    /** --------------------------------------------------------------------
     *  1. Basic getters / setters and toString()
     * -------------------------------------------------------------------- */
    @Test
    public void testNameAndToString() {
        StringAppender appender = new StringAppender();
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // toString must contain the class name and the appender name
        String s = appender.toString();
        assertTrue(s.contains(StringAppender.class.getName()));
        assertTrue(s.contains("[myAppender]"));
    }

    /** --------------------------------------------------------------------
     *  2. Life‑cycle start / stop / isStarted()
     * -------------------------------------------------------------------- */
    @Test
    public void testStartStopLifecycle() {
        StringAppender appender = new StringAppender();

        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /** --------------------------------------------------------------------
     *  3. doAppend does nothing when the appender is not started
     * -------------------------------------------------------------------- */
    @Test
    public void testDoAppendWhenNotStarted() throws Exception {
        StringAppender appender = new StringAppender();
        appender.setName("notStarted");

        // appender is *not* started
        appender.doAppend("event1");
        assertTrue(appender.getReceived().isEmpty());

        // statusRepeatCount should have been incremented once
        assertEquals(1, getPrivateInt(appender, "statusRepeatCount"));
    }

    /** --------------------------------------------------------------------
     *  4. doAppend works after the appender has been started
     * -------------------------------------------------------------------- */
    @Test
    public void testDoAppendWhenStarted() throws Exception {
        StringAppender appender = new StringAppender();
        appender.start();

        appender.doAppend("first");
        appender.doAppend("second");

        List<String> received = appender.getReceived();
        assertEquals(2, received.size());
        assertEquals("first", received.get(0));
        assertEquals("second", received.get(1));

        // no warning status should be recorded → statusRepeatCount stays 0
        assertEquals(0, getPrivateInt(appender, "statusRepeatCount"));
    }

    /** --------------------------------------------------------------------
     *  5. Guard prevents recursive doAppend() calls
     * -------------------------------------------------------------------- */
    @Test
    public void testGuardPreventsRecursiveCall() throws Exception {
        StringAppender appender = new StringAppender();
        appender.start();
        appender.enableRecursiveCall();   // append() will call doAppend() again

        appender.doAppend("root");

        // Only the original event should be recorded; the recursive call is ignored.
        List<String> received = appender.getReceived();
        assertEquals(1, received.size());
        assertEquals("root", received.get(0));

        // guard must be false after the call returns
        assertFalse((Boolean) getPrivateBoolean(appender, "guard"));
    }

    /** --------------------------------------------------------------------
     *  6. Filter chain DENY stops the event from reaching append()
     * -------------------------------------------------------------------- */
    @Test
    public void testDoAppendFilterDeniesEvent() throws Exception {
        StringAppender appender = new StringAppender();
        appender.start();

        DecisionFilter denyFilter = new DecisionFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);

        appender.doAppend("shouldBeFiltered");
        assertTrue(appender.getReceived().isEmpty());

        // The filter chain decision must be DENY
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("any"));
    }

    /** --------------------------------------------------------------------
     *  7. Filter chain ACCEPT or NEUTRAL allow the event to be appended
     * -------------------------------------------------------------------- */
    @Test
    public void testDoAppendFilterAcceptOrNeutral() throws Exception {
        StringAppender appender = new StringAppender();
        appender.start();

        // first a neutral filter
        DecisionFilter neutral = new DecisionFilter(FilterReply.NEUTRAL);
        appender.addFilter(neutral);
        // then an accept filter
        DecisionFilter accept = new DecisionFilter(FilterReply.ACCEPT);
        appender.addFilter(accept);

        appender.doAppend("event");

        // event must have been appended
        assertEquals(1, appender.getReceived().size());
        assertEquals("event", appender.getReceived().get(0));
    }

    /** --------------------------------------------------------------------
     *  8. Exceptions thrown by append() are caught and do not break future calls
     * -------------------------------------------------------------------- */
    @Test
    public void testDoAppendExceptionHandling() throws Exception {
        StringAppender appender = new StringAppender();
        appender.start();

        // make append() throw a RuntimeException
        appender.setException(new RuntimeException("boom"));
        appender.doAppend("badEvent");               // first call – exception suppressed
        assertEquals(0, appender.getReceived().size());

        // exceptionCount should have been incremented once
        assertEquals(1, getPrivateInt(appender, "exceptionCount"));

        // subsequent call with a healthy appender must succeed
        appender.setException(null);
        appender.doAppend("goodEvent");
        assertEquals(1, appender.getReceived().size());
        assertEquals("goodEvent", appender.getReceived().get(0));
    }

    /** --------------------------------------------------------------------
     *  9. Exception count stops growing after ALLOWED_REPEATS (5)
     * -------------------------------------------------------------------- */
    @Test
    public void testExceptionCountLimit() throws Exception {
        StringAppender appender = new StringAppender();
        appender.start();
        appender.setException(new RuntimeException("always fails"));

        // invoke 7 times – only first 5 should increase the counter
        for (int i = 0; i < 7; i++) {
            appender.doAppend("e" + i);
        }
        assertEquals(AppenderBase.ALLOWED_REPEATS, getPrivateInt(appender, "exceptionCount"));
    }

    /** --------------------------------------------------------------------
     * 10. Filter management (add, clear, copy) works as expected
     * -------------------------------------------------------------------- */
    @Test
    public void testFilterManagement() {
        StringAppender appender = new StringAppender();

        DecisionFilter f1 = new DecisionFilter(FilterReply.NEUTRAL);
        DecisionFilter f2 = new DecisionFilter(FilterReply.DENY);

        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(f1));
        assertTrue(copy.contains(f2));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  Utility to read the private boolean field "guard"
     * -------------------------------------------------------------------- */
    private static boolean getPrivateBoolean(AppenderBase<?> appender, String fieldName) throws Exception {
        Field f = AppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getBoolean(appender);
    }
}
