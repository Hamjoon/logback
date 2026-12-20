package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UnsynchronizedAppenderBaseTest {

    private static final String APPENDER_NAME = "myAppender";

    /**
     * Minimal concrete implementation of {@link UnsynchronizedAppenderBase}
     * that simply records the last appended event.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        String lastAppended = null;
        boolean throwOnAppend = false;

        @Override
        protected void append(String eventObject) {
            if (throwOnAppend) {
                throw new RuntimeException("forced exception");
            }
            lastAppended = eventObject;
        }
    }

    /**
     * Simple filter that always returns the supplied {@link FilterReply}.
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

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        appender.setName(APPENDER_NAME);
    }

    /* --------------------------------------------------------------------- *
     *  1.  Public API: getName / setName
     * --------------------------------------------------------------------- */
    @Test
    public void testGetSetName() {
        assertEquals(APPENDER_NAME, appender.getName());

        String newName = "newName";
        appender.setName(newName);
        assertEquals(newName, appender.getName());
    }

    /* --------------------------------------------------------------------- *
     *  2.  Life‑cycle methods: start / stop / isStarted
     * --------------------------------------------------------------------- */
    @Test
    public void testLifeCycle() {
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  3.  toString()
     * --------------------------------------------------------------------- */
    @Test
    public void testToStringContainsClassAndName() {
        String s = appender.toString();
        assertThat(s, startsWith(TestAppender.class.getName()));
        assertThat(s, containsString("[" + APPENDER_NAME + "]"));
    }

    /* --------------------------------------------------------------------- *
     *  4.  Filter handling (add / clear / list)
     * --------------------------------------------------------------------- */
    @Test
    public void testFilterManagement() {
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        FixedReplyFilter f1 = new FixedReplyFilter(FilterReply.NEUTRAL);
        FixedReplyFilter f2 = new FixedReplyFilter(FilterReply.DENY);
        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size());
        assertThat(list, hasItems(f1, f2));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  5.  getFilterChainDecision()
     * --------------------------------------------------------------------- */
    @Test
    public void testGetFilterChainDecision() {
        FixedReplyFilter deny = new FixedReplyFilter(FilterReply.DENY);
        FixedReplyFilter accept = new FixedReplyFilter(FilterReply.ACCEPT);
        appender.addFilter(deny);
        appender.addFilter(accept); // first filter decides, second is ignored

        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.DENY, decision);
    }

    /* --------------------------------------------------------------------- *
     *  6.  Normal doAppend flow (started, filter neutral)
     * --------------------------------------------------------------------- */
    @Test
    public void testDoAppendNormal() {
        appender.start(); // must be started
        FixedReplyFilter neutral = new FixedReplyFilter(FilterReply.NEUTRAL);
        appender.addFilter(neutral);

        String event = "event1";
        appender.doAppend(event);

        assertEquals(event, appender.lastAppended);
    }

    /* --------------------------------------------------------------------- *
     *  7.  doAppend when appender not started – status repeat limit
     * --------------------------------------------------------------------- */
    @Test
    public void testDoAppendNotStartedRepeats() throws Exception {
        // appender is *not* started
        for (int i = 0; i < UnsynchronizedAppenderBase.ALLOWED_REPEATS + 2; i++) {
            appender.doAppend("e" + i);
        }

        // Use reflection to check the private counter
        Field repeatField = UnsynchronizedAppenderBase.class.getDeclaredField("statusRepeatCount");
        repeatField.setAccessible(true);
        int count = (int) repeatField.get(appender);
        // The counter should have been incremented exactly ALLOWED_REPEATS + 2 times
        // because the method increments before the limit check.
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS + 2, count);
    }

    /* --------------------------------------------------------------------- *
     *  8.  doAppend with a DENY filter – append must NOT be called
     * --------------------------------------------------------------------- */
    @Test
    public void testDoAppendFilteredOut() {
        appender.start();
        FixedReplyFilter deny = new FixedReplyFilter(FilterReply.DENY);
        appender.addFilter(deny);

        appender.doAppend("shouldBeIgnored");
        assertNull(appender.lastAppended);
    }

    /* --------------------------------------------------------------------- *
     *  9.  doAppend when append() throws – exception repeat limit
     * --------------------------------------------------------------------- */
    @Test
    public void testDoAppendExceptionHandling() throws Exception {
        appender.start();
        appender.throwOnAppend = true; // force RuntimeException

        for (int i = 0; i < UnsynchronizedAppenderBase.ALLOWED_REPEATS + 3; i++) {
            appender.doAppend("bad");
        }

        // Verify that the private exceptionCount field matches the number of invocations
        Field excField = UnsynchronizedAppenderBase.class.getDeclaredField("exceptionCount");
        excField.setAccessible(true);
        int excCount = (int) excField.get(appender);
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS + 3, excCount);
    }

    /* --------------------------------------------------------------------- *
     * 10. Guard re‑entry protection – calling doAppend recursively must be ignored
     * --------------------------------------------------------------------- */
    @Test
    public void testGuardPreventsReEntry() {
        // Subclass that attempts to re‑enter doAppend from within append()
        class ReEntrantAppender extends UnsynchronizedAppenderBase<String> {
            @Override
            protected void append(String eventObject) {
                // second call should be ignored because guard is already true
                UnsynchronizedAppenderBaseTest.this.appender.doAppend("inner");
                // record that outer append was executed
                lastAppended = eventObject;
            }
            String lastAppended = null;
        }

        ReEntrantAppender ra = new ReEntrantAppender();
        ra.setName("reEntrant");
        ra.start();

        ra.doAppend("outer");
        // The inner call should have been ignored, so only outer event is recorded
        assertEquals("outer", ra.lastAppended);
    }
}
