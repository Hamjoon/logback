package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.junit.Before;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderBaseTest {

    /** A very small concrete Appender used only for testing. */
    private static class StringAppender extends AppenderBase<String> {

        /** Records every event that reached the concrete {@code append} method. */
        final List<String> appended = new ArrayList<>();

        /** Allows the test to inject an exception when {@code append} is called. */
        RuntimeException toThrow = null;

        @Override
        protected void append(String eventObject) {
            if (toThrow != null) {
                throw toThrow;
            }
            appended.add(eventObject);
        }
    }

    /** A filter that returns a configurable {@link FilterReply}. */
    private static class ConfigurableFilter extends Filter<String> {
        private final FilterReply reply;

        ConfigurableFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    private StringAppender appender;

    @Before
    public void setUp() {
        appender = new StringAppender();
        appender.setName("testAppender");
    }

    // -----------------------------------------------------------------------
    //  List of public methods (including inherited) that we will test
    // -----------------------------------------------------------------------
    // String getName()
    // void setName(String)
    // void start()
    // void stop()
    // boolean isStarted()
    // String toString()
    // void addFilter(Filter<E>)
    // void clearAllFilters()
    // List<Filter<E>> getCopyOfAttachedFiltersList()
    // FilterReply getFilterChainDecision(E)
    // void doAppend(E)  (throws LogbackException)
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testNameGetterSetter() {
        assertEquals("testAppender", appender.getName());

        appender.setName("newName");
        assertEquals("newName", appender.getName());
    }

    @Test
    public void testStartStopLifecycle() {
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testToStringContainsClassNameAndAppenderName() {
        appender.start();
        String s = appender.toString();
        assertThat(s, startsWith(StringAppender.class.getName()));
        assertThat(s, containsString("[testAppender]"));
    }

    @Test
    public void testDoAppendWhenStartedCallsAppend() {
        appender.start();
        appender.doAppend("event1");
        assertEquals(1, appender.appended.size());
        assertEquals("event1", appender.appended.get(0));
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotCallAppend() {
        // appender is not started by default
        appender.doAppend("event2");
        assertTrue(appender.appended.isEmpty());
    }

    // -----------------------------------------------------------------------
    //  Guard (re‑entrancy) tests
    // -----------------------------------------------------------------------

    @Test
    public void testGuardPreventsRecursiveDoAppend() {
        appender.start();

        // Subclass that calls doAppend from inside append
        StringAppender recursive = new StringAppender() {
            @Override
            protected void append(String eventObject) {
                // First call records the event
                appended.add(eventObject);
                // Attempt a recursive call – should be ignored because guard is true
                doAppend(eventObject + "-recursive");
            }
        };
        recursive.start();
        recursive.doAppend("root");
        // Only the original event should be recorded; recursive call is suppressed
        assertEquals(1, recursive.appended.size());
        assertEquals("root", recursive.appended.get(0));
    }

    // -----------------------------------------------------------------------
    //  Exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testAppendExceptionIsCaughtAndDoesNotPropagate() {
        appender.start();
        appender.toThrow = new RuntimeException("boom");
        // The exception must be swallowed – the test will fail if it propagates
        appender.doAppend("event");
        // No event should be stored because append threw
        assertTrue(appender.appended.isEmpty());
    }

    // -----------------------------------------------------------------------
    //  Filter chain tests
    // -----------------------------------------------------------------------

    @Test
    public void testFilterDenyPreventsAppend() {
        appender.addFilter(new ConfigurableFilter(FilterReply.DENY));
        appender.start();

        appender.doAppend("deniedEvent");
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testFilterAcceptAllowsAppend() {
        appender.addFilter(new ConfigurableFilter(FilterReply.ACCEPT));
        appender.start();

        appender.doAppend("acceptedEvent");
        assertEquals(1, appender.appended.size());
        assertEquals("acceptedEvent", appender.appended.get(0));
    }

    @Test
    public void testFilterNeutralFallsThroughToNextFilter() {
        // First filter returns NEUTRAL, second returns ACCEPT
        appender.addFilter(new ConfigurableFilter(FilterReply.NEUTRAL));
        appender.addFilter(new ConfigurableFilter(FilterReply.ACCEPT));
        appender.start();

        appender.doAppend("neutralThenAccept");
        assertEquals(1, appender.appended.size());
        assertEquals("neutralThenAccept", appender.appended.get(0));
    }

    @Test
    public void testGetFilterChainDecisionMatchesFilterImplementation() {
        ConfigurableFilter filter = new ConfigurableFilter(FilterReply.DENY);
        appender.addFilter(filter);
        appender.start();

        FilterReply decision = appender.getFilterChainDecision("any");
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    public void testClearAllFiltersRemovesFilters() {
        appender.addFilter(new ConfigurableFilter(FilterReply.DENY));
        appender.addFilter(new ConfigurableFilter(FilterReply.ACCEPT));
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size());

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // After clearing, an event should be appended (no DENY filter present)
        appender.start();
        appender.doAppend("afterClear");
        assertEquals(1, appender.appended.size());
    }

    @Test
    public void testGetCopyOfAttachedFiltersListReturnsIndependentList() {
        ConfigurableFilter filter = new ConfigurableFilter(FilterReply.NEUTRAL);
        appender.addFilter(filter);
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();

        // The returned list should contain the filter we added
        assertEquals(1, copy.size());
        assertSame(filter, copy.get(0));

        // Modifying the returned list must not affect the internal chain
        copy.clear();
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size());
    }

    // -----------------------------------------------------------------------
    //  Edge case tests for repeated warnings / errors (internal counters)
    // -----------------------------------------------------------------------

    @Test
    public void testDoAppendRepeatedCallsWhenNotStartedDoNotThrow() {
        // Call doAppend more than ALLOWED_REPEATS (5) times while not started.
        // The method should simply ignore further calls without throwing.
        for (int i = 0; i < 10; i++) {
            appender.doAppend("event-" + i);
        }
        // No event should have been appended.
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testDoAppendRepeatedExceptionsDoNotPropagate() {
        appender.start();
        appender.toThrow = new RuntimeException("forced");

        // Invoke more than ALLOWED_REPEATS times; all calls must be swallowed.
        for (int i = 0; i < 10; i++) {
            appender.doAppend("event-" + i);
        }
        // No events recorded because each append threw.
        assertTrue(appender.appended.isEmpty());
    }
}
