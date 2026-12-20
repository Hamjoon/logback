package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderBaseTest {

    /* -------------------------------------------------------------
     *  Helper concrete implementation of the abstract AppenderBase
     * ------------------------------------------------------------- */
    private static class TestAppender extends AppenderBase<String> {
        private final List<String> events = new ArrayList<>();
        private boolean throwOnAppend = false;
        private int appendCalls = 0;

        @Override
        protected void append(String eventObject) {
            appendCalls++;
            if (throwOnAppend) {
                throw new RuntimeException("forced exception");
            }
            events.add(eventObject);
        }

        public List<String> getEvents() {
            return events;
        }

        public int getAppendCalls() {
            return appendCalls;
        }

        public void setThrowOnAppend(boolean flag) {
            this.throwOnAppend = flag;
        }
    }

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

    /* -------------------------------------------------------------
     *  1. Public API extraction (documented in comments)
     * -------------------------------------------------------------
     * public String getName()
     * public void setName(String name)
     * public void start()
     * public void stop()
     * public boolean isStarted()
     * public String toString()
     * public void addFilter(Filter<E> newFilter)
     * public void clearAllFilters()
     * public List<Filter<E>> getCopyOfAttachedFiltersList()
     * public FilterReply getFilterChainDecision(E event)
     * public synchronized void doAppend(E eventObject)
     */

    /* -------------------------------------------------------------
     *  Basic functionality tests for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testNameGetterSetter() {
        TestAppender appender = new TestAppender();
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
    }

    @Test
    public void testStartStopIsStarted() {
        TestAppender appender = new TestAppender();

        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testToStringContainsClassNameAndName() {
        TestAppender appender = new TestAppender();
        appender.setName("test");
        String s = appender.toString();
        assertTrue(s.contains(TestAppender.class.getName()));
        assertTrue(s.contains("[test]"));
    }

    @Test
    public void testAddClearFiltersAndCopy() {
        TestAppender appender = new TestAppender();
        TestFilter filter1 = new TestFilter(FilterReply.NEUTRAL);
        TestFilter filter2 = new TestFilter(FilterReply.DENY);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertSame(filter1, copy.get(0));
        assertSame(filter2, copy.get(1));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testGetFilterChainDecision() {
        TestAppender appender = new TestAppender();
        TestFilter denyFilter = new TestFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);
        appender.start();

        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    public void testDoAppendWhenStartedAndNoFilters() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.doAppend("msg1");

        assertEquals(1, appender.getEvents().size());
        assertEquals("msg1", appender.getEvents().get(0));
    }

    /* -------------------------------------------------------------
     *  Edge‑case & exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testDoAppendWhenNotStartedDoesNotAppend() {
        TestAppender appender = new TestAppender(); // not started
        appender.doAppend("shouldBeIgnored");
        assertTrue(appender.getEvents().isEmpty());
    }

    @Test
    public void testDoAppendFilteredOutByDenyFilter() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new TestFilter(FilterReply.DENY));
        appender.start();

        appender.doAppend("filteredMessage");
        assertTrue(appender.getEvents().isEmpty());
    }

    @Test
    public void testGuardPreventsReentrancy() {
        // Subclass that calls doAppend from within append()
        class ReentrantAppender extends AppenderBase<String> {
            private final List<String> events = new ArrayList<>();
            private int appendCalls = 0;

            @Override
            protected void append(String eventObject) {
                appendCalls++;
                // attempt to re‑enter doAppend – should be ignored by guard
                doAppend(eventObject + "-reentrant");
                events.add(eventObject);
            }

            public List<String> getEvents() {
                return events;
            }

            public int getAppendCalls() {
                return appendCalls;
            }
        }

        ReentrantAppender appender = new ReentrantAppender();
        appender.start();
        appender.doAppend("first");

        // Only one append call should have been performed, and only the original
        // event should be stored (the re‑entrant call is ignored).
        assertEquals(1, appender.getAppendCalls());
        assertEquals(1, appender.getEvents().size());
        assertEquals("first", appender.getEvents().get(0));
    }

    @Test
    public void testAppendExceptionIsCaughtAndDoesNotPropagate() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.setThrowOnAppend(true);

        // The exception thrown by append() must be caught inside doAppend()
        // – the test passes if no exception reaches this point.
        appender.doAppend("willThrow");

        // No event should have been recorded because append failed.
        assertTrue(appender.getEvents().isEmpty());

        // After the failure, the appender should still be usable.
        appender.setThrowOnAppend(false);
        appender.doAppend("second");
        assertEquals(1, appender.getEvents().size());
        assertEquals("second", appender.getEvents().get(0));
    }
}
