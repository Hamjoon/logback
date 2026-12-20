package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class NOPAppenderTest {

    /**
     * Helper method that creates a fresh NOPAppender instance.
     */
    private NOPAppender<String> createAppender() {
        NOPAppender<String> appender = new NOPAppender<>();
        // The AppenderBase constructor does not start the appender automatically.
        // Most tests will start it explicitly when needed.
        return appender;
    }

    /* -------------------------------------------------
     *  Public API extracted from NOPAppender (via inheritance)
     *  -------------------------------------------------
     *  String getName()
     *  void setName(String name)
     *  void start()
     *  void stop()
     *  boolean isStarted()
     *  void doAppend(E eventObject)          // from Appender<E>
     *  String toString()
     *  void addFilter(Filter<E> newFilter)   // not exercised (cannot subclass Filter)
     *  void clearAllFilters()
     *  List<Filter<E>> getCopyOfAttachedFiltersList()
     *  FilterReply getFilterChainDecision(E event)
     * ------------------------------------------------- */

    // -----------------------------------------------------------------
    // Basic functionality tests (one per public method)
    // -----------------------------------------------------------------

    @Test
    public void testNameGetterSetter() {
        NOPAppender<String> appender = createAppender();
        assertNull("Default name should be null", appender.getName());

        String testName = "myNOPAppender";
        appender.setName(testName);
        assertEquals("Getter should return the name set via setter", testName, appender.getName());
    }

    @Test
    public void testStartStopLifecycle() {
        NOPAppender<String> appender = createAppender();

        // initially not started
        assertFalse("Appender should not be started initially", appender.isStarted());

        // start it
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // stop it
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    @Test
    public void testDoAppendWhenStarted() {
        NOPAppender<String> appender = createAppender();
        appender.start();   // must be started for doAppend to be effective

        // The NOPAppender's append method does nothing, so we simply verify that
        // no exception is thrown for a normal (non‑null) event.
        try {
            appender.doAppend("some event");
        } catch (Exception e) {
            fail("doAppend should not throw any exception for a normal event, but got: " + e);
        }
    }

    @Test
    public void testDoAppendWhenNotStarted() {
        NOPAppender<String> appender = createAppender();

        // According to AppenderBase contract, calling doAppend while the appender
        // is not started should be ignored (no exception). Verify that behaviour.
        try {
            appender.doAppend("event while stopped");
        } catch (Exception e) {
            fail("doAppend should be a no‑op when the appender is not started, but threw: " + e);
        }
    }

    @Test
    public void testDoAppendWithNullEvent() {
        NOPAppender<String> appender = createAppender();
        appender.start();

        // Null events are legal in Logback – the framework simply discards them.
        // Verify that NOPAppender tolerates a null argument.
        try {
            appender.doAppend(null);
        } catch (Exception e) {
            fail("doAppend should handle null events without throwing, but got: " + e);
        }
    }

    @Test
    public void testToStringNotNull() {
        NOPAppender<String> appender = createAppender();
        String repr = appender.toString();
        assertNotNull("toString() must never return null", repr);
        // The default implementation includes the class name; check that.
        assertTrue("toString() should contain the simple class name",
                repr.contains(NOPAppender.class.getSimpleName()));
    }

    @Test
    public void testFilterCollectionInitiallyEmpty() {
        NOPAppender<String> appender = createAppender();

        List<?> filters = appender.getCopyOfAttachedFiltersList();
        assertNotNull("Filter list must never be null", filters);
        assertTrue("Newly created appender should have no attached filters", filters.isEmpty());
    }

    @Test
    public void testClearAllFiltersLeavesListEmpty() {
        NOPAppender<String> appender = createAppender();

        // Clear when there are no filters – should remain empty and not fail.
        appender.clearAllFilters();

        List<?> filters = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should still be empty after clearAllFilters()", filters.isEmpty());
    }

    @Test
    public void testGetFilterChainDecisionReturnsNeutralForNullEvent() {
        NOPAppender<String> appender = createAppender();

        // When there are no filters, the default decision is NEUTRAL.
        // The exact enum constant name is FilterReply.NEUTRAL.
        FilterReply decision = appender.getFilterChainDecision(null);
        assertEquals("With no filters, the filter chain decision should be NEUTRAL",
                FilterReply.NEUTRAL, decision);
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception scenario tests
    // -----------------------------------------------------------------

    @Test
    public void testMultipleStartCallsAreIdempotent() {
        NOPAppender<String> appender = createAppender();
        appender.start();
        assertTrue(appender.isStarted());

        // calling start again should keep the appender started and not throw
        appender.start();
        assertTrue(appender.isStarted());
    }

    @Test
    public void testMultipleStopCallsAreIdempotent() {
        NOPAppender<String> appender = createAppender();
        appender.start();
        appender.stop();
        assertFalse(appender.isStarted());

        // calling stop again should keep the appender stopped and not throw
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testSetNameAfterStart() {
        NOPAppender<String> appender = createAppender();
        appender.start();

        // Changing the name after the appender has been started should be allowed.
        String newName = "postStartName";
        appender.setName(newName);
        assertEquals(newName, appender.getName());
    }

    @Test
    public void testDoAppendAfterStopIsIgnored() {
        NOPAppender<String> appender = createAppender();
        appender.start();
        appender.stop();

        // After stop, doAppend should be ignored and must not throw.
        try {
            appender.doAppend("event after stop");
        } catch (Exception e) {
            fail("doAppend after stop should be ignored, not throw, but got: " + e);
        }
    }

    @Test
    public void testDoAppendConcurrentCalls() throws InterruptedException {
        final NOPAppender<String> appender = createAppender();
        appender.start();

        // Spawn several threads that call doAppend concurrently.
        // Since NOPAppender does nothing, this mainly checks thread‑safety of the
        // AppenderBase implementation (which synchronizes doAppend).
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> appender.doAppend("concurrent event"));
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join(); // wait for completion

        // If we reach here without exception, the concurrent usage is safe.
    }

}
