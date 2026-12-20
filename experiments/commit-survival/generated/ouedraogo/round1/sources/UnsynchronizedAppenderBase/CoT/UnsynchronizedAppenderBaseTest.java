package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class UnsynchronizedAppenderBaseTest {

    /*** A minimal concrete implementation of UnsynchronizedAppenderBase for testing ***/
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        List<String> appended = new ArrayList<>();
        boolean throwException = false;
        boolean reEnter = false;

        @Override
        protected void append(String eventObject) {
            if (throwException) {
                throw new RuntimeException("forced exception");
            }
            if (reEnter) {
                // attempt a re‑entrant call – this should be ignored by the guard
                super.doAppend("re‑entrant");
            }
            appended.add(eventObject);
        }

        /** helper to clear recorded events */
        void clear() {
            appended.clear();
        }
    }

    /*** Simple Filters used in the tests ***/
    private static class DenyFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.DENY;
        }
    }

    private static class NeutralFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        appender.setName("testAppender");
    }

    /*** 1. Public method list (extracted for reference) ***/
    // public String getName()
    // public void doAppend(E eventObject)
    // public void setName(String name)
    // public void start()
    // public void stop()
    // public boolean isStarted()
    // public String toString()
    // public void addFilter(Filter<E> newFilter)
    // public void clearAllFilters()
    // public List<Filter<E>> getCopyOfAttachedFiltersList()
    // public FilterReply getFilterChainDecision(E event)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testSetNameAndGetName() {
        assertEquals("testAppender", appender.getName());
        appender.setName("newName");
        assertEquals("newName", appender.getName());
    }

    @Test
    public void testStartStopIsStarted() {
        assertFalse(appender.isStarted());
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testToStringContainsClassNameAndAppenderName() {
        String s = appender.toString();
        assertTrue(s.contains(TestAppender.class.getName()));
        assertTrue(s.contains("testAppender"));
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotCallAppend() {
        // appender is not started by default
        appender.doAppend("event");
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testDoAppendWhenStartedCallsAppend() {
        appender.start();
        appender.doAppend("event1");
        assertEquals(1, appender.appended.size());
        assertEquals("event1", appender.appended.get(0));
    }

    @Test
    public void testDoAppendWithDenyFilterDoesNotAppend() {
        appender.start();
        appender.addFilter(new DenyFilter());
        appender.doAppend("eventDenied");
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testDoAppendWithNeutralFilterAppends() {
        appender.start();
        appender.addFilter(new NeutralFilter());
        appender.doAppend("eventNeutral");
        assertEquals(1, appender.appended.size());
        assertEquals("eventNeutral", appender.appended.get(0));
    }

    @Test
    public void testDoAppendWithNullEventDoesNotThrow() {
        appender.start();
        // No filter – null should simply be passed to append
        appender.doAppend(null);
        assertEquals(1, appender.appended.size());
        assertNull(appender.appended.get(0));
    }

    /*** 3. Edge‑case / exception handling tests ***/

    @Test
    public void testDoAppendWhenAppendThrowsExceptionDoesNotPropagate() {
        appender.start();
        appender.throwException = true;
        // The exception should be caught inside doAppend – test that the test does not fail
        appender.doAppend("badEvent");
        // No event should be recorded because append threw
        assertTrue(appender.appended.isEmpty());
        // Reset flag for further tests
        appender.throwException = false;
    }

    @Test
    public void testGuardPreventsReEntry() {
        appender.start();
        appender.reEnter = true;
        appender.doAppend("outer");
        // The re‑entrant call should be ignored, therefore only the outer event is recorded
        assertEquals(1, appender.appended.size());
        assertEquals("outer", appender.appended.get(0));
    }

    /*** 4. Filter chain manipulation tests ***/

    @Test
    public void testAddAndClearFilters() {
        appender.start();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        Filter<String> f1 = new NeutralFilter();
        Filter<String> f2 = new DenyFilter();

        appender.addFilter(f1);
        appender.addFilter(f2);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size());
        assertTrue(list.contains(f1));
        assertTrue(list.contains(f2));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testGetFilterChainDecisionDirectly() {
        appender.start();
        appender.addFilter(new DenyFilter());
        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.DENY, decision);
    }
}
