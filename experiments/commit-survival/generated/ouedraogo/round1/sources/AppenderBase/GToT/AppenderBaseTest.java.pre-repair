/*****************************************************************************************
 * JUnit‑4 test suite for ch.qos.logback.core.AppenderBase
 *
 * The test suite follows the steps described in the task:
 *
 * 1. Extract public methods (including inherited ones) and their signatures.
 * 2. Provide a basic test for each method verifying its normal behaviour.
 * 3. Identify edge‑cases / exception scenarios for each method.
 * 4. Add dedicated tests for those edge‑cases.
 * 5. Merge everything into a single test class: AppenderBaseTest.
 *
 * Only real objects that can be instantiated from the supplied APIs are used.
 * No mocking or subclassing of library interfaces (except the required concrete
 * TestAppender that extends the abstract AppenderBase).
 *****************************************************************************************/

package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.LogbackException;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Concrete implementation of AppenderBase used exclusively for testing.
 * It records every event passed to {@code append} in an internal list.
 * The behaviour can be tweaked via flags to provoke re‑entrancy or exceptions.
 */
class TestAppender extends AppenderBase<String> {

    private final List<String> appendedEvents = new ArrayList<>();
    /** When true, {@code append} will throw a RuntimeException. */
    boolean throwException = false;
    /** When true, {@code append} will call {@code doAppend} again (re‑entrancy test). */
    boolean reenter = false;

    @Override
    protected void append(String eventObject) {
        if (throwException) {
            throw new RuntimeException("forced exception");
        }
        if (reenter) {
            // Re‑enter doAppend – the guard flag should prevent an infinite loop.
            super.doAppend(eventObject);
            return;
        }
        appendedEvents.add(eventObject);
    }

    List<String> getAppendedEvents() {
        return appendedEvents;
    }

    void reset() {
        appendedEvents.clear();
        throwException = false;
        reenter = false;
        // reset the internal counters of AppenderBase
        // (statusRepeatCount & exceptionCount are private – we rely on start/stop to clear guard)
    }
}

/**
 * Simple filter implementation that returns a configurable {@link FilterReply}.
 */
class SimpleFilter extends Filter<String> implements LifeCycle {
    private FilterReply reply = FilterReply.NEUTRAL;
    private boolean started = false;

    SimpleFilter(FilterReply reply) {
        this.reply = reply;
    }

    @Override
    public FilterReply decide(String event) {
        return reply;
    }

    @Override
    public void start() {
        started = true;
    }

    @Override
    public void stop() {
        started = false;
    }

    @Override
    public boolean isStarted() {
        return started;
    }
}

/**
 * Test suite for AppenderBase.
 */
public class AppenderBaseTest {

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        // Give the appender a name so that status messages contain something meaningful.
        appender.setName("testAppender");
        // Ensure a fresh start for each test.
        appender.start();
    }

    /* -------------------------------------------------------------------------
     *  1. PUBLIC API EXTRACTION (for reference only)
     * -------------------------------------------------------------------------
     *
     * AppenderBase<E> (public methods)
     *
     *   String getName()
     *   void setName(String name)
     *   void start()
     *   void stop()
     *   boolean isStarted()
     *   String toString()
     *   void addFilter(Filter<E> newFilter)
     *   void clearAllFilters()
     *   List<Filter<E>> getCopyOfAttachedFiltersList()
     *   FilterReply getFilterChainDecision(E event)
     *   void doAppend(E eventObject)          // synchronized, declared in Appender<E>
     *
     *   // protected/abstract
     *   abstract void append(E eventObject)
     *
     * ------------------------------------------------------------------------- */

    /* -------------------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS (one per public method)
     * ------------------------------------------------------------------------- */

    @Test
    public void testGetAndSetName() {
        assertEquals("testAppender", appender.getName());

        appender.setName("newName");
        assertEquals("newName", appender.getName());
    }

    @Test
    public void testStartStopAndIsStarted() {
        appender.stop();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());
    }

    @Test
    public void testToStringFormat() {
        String s = appender.toString();
        assertTrue(s.startsWith(TestAppender.class.getName()));
        assertTrue(s.contains("[testAppender]"));
    }

    @Test
    public void testAddAndClearFilters() {
        SimpleFilter filter = new SimpleFilter(FilterReply.DENY);
        appender.addFilter(filter);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size());
        assertSame(filter, list.get(0));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testGetCopyOfAttachedFiltersListIsCopy() {
        SimpleFilter filter = new SimpleFilter(FilterReply.ACCEPT);
        appender.addFilter(filter);
        List<Filter<String>> first = appender.getCopyOfAttachedFiltersList();
        first.clear(); // modifying the returned list must not affect the internal list
        List<Filter<String>> second = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, second.size());
    }

    @Test
    public void testGetFilterChainDecisionNeutral() {
        // No filters => NEUTRAL (i.e. the default decision from FilterAttachableImpl)
        FilterReply decision = appender.getFilterChainDecision("any-event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testDoAppendWhenStartedAndNoFilters() {
        appender.doAppend("event1");
        assertEquals(1, appender.getAppendedEvents().size());
        assertEquals("event1", appender.getAppendedEvents().get(0));
    }

    /* -------------------------------------------------------------------------
     *  3. EDGE‑CASE & EXCEPTION SCENARIOS
     * -------------------------------------------------------------------------
     *
     *   a) doAppend called before the appender is started → append must NOT be invoked.
     *   b) Filter chain returns DENY → append must NOT be invoked.
     *   c) Filter chain returns ACCEPT/NEUTRAL → append must be invoked.
     *   d) Re‑entrancy (guard flag) → second call to doAppend inside append must be ignored.
     *   e) append throws an exception → doAppend must catch it and continue operating.
     *   f) Multiple successive failures → only the first ALLOWED_REPEATS (5) errors are logged.
     *   g) Null event object handling – should not cause NPE when no filter is present.
     * ------------------------------------------------------------------------- */

    @Test
    public void testDoAppendWhenNotStarted() {
        appender.stop(); // make sure it is not started
        appender.doAppend("event-not-started");
        // No event should be recorded because the appender is not started.
        assertTrue(appender.getAppendedEvents().isEmpty());
    }

    @Test
    public void testDoAppendFilterDeniesEvent() {
        SimpleFilter denyFilter = new SimpleFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);
        appender.doAppend("denied-event");
        assertTrue(appender.getAppendedEvents().isEmpty());
    }

    @Test
    public void testDoAppendFilterAcceptsEvent() {
        SimpleFilter acceptFilter = new SimpleFilter(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        appender.doAppend("accepted-event");
        assertEquals(1, appender.getAppendedEvents().size());
        assertEquals("accepted-event", appender.getAppendedEvents().get(0));
    }

    @Test
    public void testDoAppendReentrancyGuard() {
        // configure the appender to re‑enter doAppend from within append()
        appender.reenter = true;
        appender.doAppend("reentrant-event");
        // The guard should have prevented the second call, therefore only ONE append
        // should be recorded.
        assertEquals(1, appender.getAppendedEvents().size());
        assertEquals("reentrant-event", appender.getAppendedEvents().get(0));
    }

    @Test
    public void testDoAppendAppendThrowsException() {
        appender.throwException = true;

        // First call – exception should be caught, no event recorded.
        appender.doAppend("bad-event");
        assertTrue(appender.getAppendedEvents().isEmpty());

        // Reset the flag so that the next call works normally.
        appender.throwException = false;
        appender.doAppend("good-event");
        assertEquals(1, appender.getAppendedEvents().size());
        assertEquals("good-event", appender.getAppendedEvents().get(0));
    }

    @Test
    public void testDoAppendMultipleFailuresDoNotPropagate() {
        appender.throwException = true;

        // Call more than ALLOWED_REPEATS times (5) – the internal counter should stop
        // logging after the limit, but the method must still swallow the exception.
        for (int i = 0; i < 7; i++) {
            try {
                appender.doAppend("fail-" + i);
            } catch (Exception e) {
                fail("doAppend must not throw even after repeated failures");
            }
        }

        // After resetting the flag, a normal event should still be processed.
        appender.throwException = false;
        appender.doAppend("recovered-event");
        assertEquals(1, appender.getAppendedEvents().size());
        assertEquals("recovered-event", appender.getAppendedEvents().get(0));
    }

    @Test
    public void testDoAppendWithNullEventWhenNoFilters() {
        // No filter present – passing null should simply be recorded (append receives null).
        appender.doAppend(null);
        assertEquals(1, appender.getAppendedEvents().size());
        assertNull(appender.getAppendedEvents().get(0));
    }

    @Test
    public void testDoAppendWithNullEventWhenFilterDenies() {
        SimpleFilter denyFilter = new SimpleFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);
        // Even though the event is null, the filter decision is evaluated first.
        appender.doAppend(null);
        assertTrue(appender.getAppendedEvents().isEmpty());
    }

    /* -------------------------------------------------------------------------
     *  4. MERGED COMPLETE TEST CLASS
     * -------------------------------------------------------------------------
     * All tests above collectively constitute the final test file.
     * ------------------------------------------------------------------------- */
}
