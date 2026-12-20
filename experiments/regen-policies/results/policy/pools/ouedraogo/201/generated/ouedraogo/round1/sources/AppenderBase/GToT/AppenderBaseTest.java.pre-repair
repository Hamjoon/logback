package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderBase}.
 * <p>
 * The suite covers:
 * <ul>
 *   <li>All public methods (basic behaviour)</li>
 *   <li>Edge cases such as re‑entrancy, filter denial, and exceptions thrown by {@code append}</li>
 *   <li>Verification that the guard flag prevents recursive {@code doAppend} calls</li>
 *   <li>Correct handling of the started / stopped life‑cycle</li>
 * </ul>
 */
public class AppenderBaseTest {

    /** Simple concrete implementation of {@link AppenderBase} that records appended events. */
    private static class TestAppender extends AppenderBase<String> {
        final List<String> appended = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            // For the re‑entrancy test we deliberately call doAppend again.
            if ("reenter".equals(eventObject)) {
                // This second call must be ignored because of the guard flag.
                super.doAppend(eventObject);
                return;
            }
            // Normal case – just record the event.
            appended.add(eventObject);
        }
    }

    /** Minimal {@link Filter} implementation that returns a pre‑configured {@link FilterReply}. */
    private static class SimpleFilter extends Filter<String> {
        private final FilterReply reply;

        SimpleFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    /** Helper to create a started appender for the happy‑path tests. */
    private TestAppender createStartedAppender() {
        TestAppender appender = new TestAppender();
        appender.setName("testAppender");
        appender.start();
        return appender;
    }

    // -------------------------------------------------------------------------
    // 1.  Public getters / setters and life‑cycle methods
    // -------------------------------------------------------------------------

    @Test
    public void testGetSetName_andToString() {
        TestAppender appender = new TestAppender();
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // toString should contain the class name and the appender name
        String s = appender.toString();
        assertTrue(s.contains(TestAppender.class.getName()));
        assertTrue(s.contains("myAppender"));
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

    // -------------------------------------------------------------------------
    // 2.  doAppend basic behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testDoAppendWhenNotStartedDoesNothing() {
        TestAppender appender = new TestAppender(); // not started
        appender.doAppend("event1");
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testDoAppendWhenStartedAppendsEvent() {
        TestAppender appender = createStartedAppender();
        appender.doAppend("event2");
        assertEquals(1, appender.appended.size());
        assertEquals("event2", appender.appended.get(0));
    }

    // -------------------------------------------------------------------------
    // 3.  Filter chain handling
    // -------------------------------------------------------------------------

    @Test
    public void testDoAppendDeniedByFilter() {
        TestAppender appender = createStartedAppender();

        SimpleFilter denyFilter = new SimpleFilter(FilterReply.DENY);
        denyFilter.start();
        appender.addFilter(denyFilter);

        appender.doAppend("event3");
        // Event must be filtered out – append() never called
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testDoAppendAcceptedByFilter() {
        TestAppender appender = createStartedAppender();

        SimpleFilter acceptFilter = new SimpleFilter(FilterReply.ACCEPT);
        acceptFilter.start();
        appender.addFilter(acceptFilter);

        appender.doAppend("event4");
        assertEquals(1, appender.appended.size());
        assertEquals("event4", appender.appended.get(0));
    }

    @Test
    public void testAddClearAndRetrieveFilters() {
        TestAppender appender = createStartedAppender();

        SimpleFilter filter1 = new SimpleFilter(FilterReply.NEUTRAL);
        SimpleFilter filter2 = new SimpleFilter(FilterReply.DENY);
        filter1.start();
        filter2.start();

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size());
        assertTrue(list.contains(filter1));
        assertTrue(list.contains(filter2));

        // After clearing, the list must be empty and the decision defaults to NEUTRAL
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("anyEvent"));
    }

    // -------------------------------------------------------------------------
    // 4.  Guard re‑entrancy protection
    // -------------------------------------------------------------------------

    @Test
    public void testGuardPreventsRecursiveDoAppend() {
        TestAppender appender = createStartedAppender();

        // The event "reenter" triggers a recursive call inside append()
        appender.doAppend("reenter");

        // Only one event should be recorded – the recursive call is ignored.
        assertEquals(1, appender.appended.size());
        assertEquals("reenter", appender.appended.get(0));
    }

    // -------------------------------------------------------------------------
    // 5.  Exception handling inside append()
    // -------------------------------------------------------------------------

    @Test
    public void testDoAppendExceptionIsCaughtAndDoesNotPropagate() {
        // Subclass that deliberately throws an exception in append()
        class ExceptionThrowingAppender extends AppenderBase<String> {
            @Override
            protected void append(String eventObject) {
                throw new RuntimeException("forced failure");
            }
        }

        ExceptionThrowingAppender appender = new ExceptionThrowingAppender();
        appender.setName("exceptionAppender");
        appender.start();

        // The call must not throw – the exception is swallowed by doAppend()
        try {
            appender.doAppend("event5");
        } catch (Exception e) {
            fail("doAppend should swallow exceptions thrown by append()");
        }

        // Since append() failed, no side‑effects are expected (no stored events)
        // (There is no observable state in this concrete class, we only verify
        // that no exception propagates.)
    }

    // -------------------------------------------------------------------------
    // 6.  Edge case: null event object
    // -------------------------------------------------------------------------

    @Test
    public void testDoAppendWithNullEventWhenStarted() {
        TestAppender appender = createStartedAppender();

        // No filter – null should be passed to append() without NPE.
        appender.doAppend(null);
        assertEquals(1, appender.appended.size());
        assertNull(appender.appended.get(0));
    }

    @Test
    public void testDoAppendWithNullEventWhenFilterDenies() {
        TestAppender appender = createStartedAppender();

        SimpleFilter denyFilter = new SimpleFilter(FilterReply.DENY);
        denyFilter.start();
        appender.addFilter(denyFilter);

        // Even though the event is null, the filter decides first and blocks the call.
        appender.doAppend(null);
        assertTrue(appender.appended.isEmpty());
    }
}
