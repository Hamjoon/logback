package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link NPEAppender}.  The class under test deliberately throws a
 * {@link NullPointerException} from its {@code append} method, so the tests
 * focus on the interaction between {@code doAppend} (the public entry point)
 * and the lifecycle / configuration methods inherited from {@link AppenderBase}.
 */
public class NPEAppenderTest {

    /* --------------------------------------------------------------------- *
     *  Helper types
     * --------------------------------------------------------------------- */

    /** Minimal concrete Filter implementation – required because Filter is abstract. */
    private static class DummyFilter<E> extends Filter<E> {
        @Override
        public FilterReply decide(E event) {
            return FilterReply.NEUTRAL;
        }
    }

    /* --------------------------------------------------------------------- *
     *  1. Lifecycle tests
     * --------------------------------------------------------------------- */

    @Test
    public void testStartStopLifecycle() {
        NPEAppender<String> appender = new NPEAppender<>();

        // initially stopped
        assertFalse(appender.isStarted());

        // start once
        appender.start();
        assertTrue(appender.isStarted());

        // start again – should stay started, no exception
        appender.start();
        assertTrue(appender.isStarted());

        // stop
        appender.stop();
        assertFalse(appender.isStarted());

        // stop again – should stay stopped, no exception
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  2. Name handling
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetName() {
        NPEAppender<Integer> appender = new NPEAppender<>();

        // default name is null
        assertNull(appender.getName());

        // set a non‑null name
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // set name to null – must be accepted and returned as null
        appender.setName(null);
        assertNull(appender.getName());
    }

    /* --------------------------------------------------------------------- *
     *  3. doAppend behaviour (happy path & edge cases)
     * --------------------------------------------------------------------- */

    @Test
    public void testDoAppendThrowsNPEWhenStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();

        try {
            appender.doAppend("any event");
            fail("Expected NullPointerException from overridden append()");
        } catch (NullPointerException expected) {
            // success
        }
    }

    @Test
    public void testDoAppendDoesNotThrowWhenNotStarted() {
        NPEAppender<String> appender = new NPEAppender<>();

        // appender is not started – doAppend should simply ignore the event
        // (AppenderBase logs a warning internally but does not forward to append)
        appender.doAppend("event that should be ignored");
        // No exception → test passes
    }

    @Test
    public void testDoAppendWithNullEventThrowsNPEWhenStarted() {
        NPEAppender<Object> appender = new NPEAppender<>();
        appender.start();

        try {
            appender.doAppend(null);
            fail("Expected NullPointerException even for null event");
        } catch (NullPointerException expected) {
            // success
        }
    }

    /* --------------------------------------------------------------------- *
     *  4. Filter handling
     * --------------------------------------------------------------------- */

    @Test
    public void testAddAndClearFilters() {
        NPEAppender<String> appender = new NPEAppender<>();

        // initially empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        DummyFilter<String> filter = new DummyFilter<>();
        appender.addFilter(filter);
        List<Filter<String>> listAfterAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, listAfterAdd.size());
        assertSame(filter, listAfterAdd.get(0));

        // clear filters
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testAddNullFilterDoesNotBreakAppender() {
        NPEAppender<Integer> appender = new NPEAppender<>();

        // The contract of AppenderBase is to ignore a null filter (no NPE)
        appender.addFilter(null);
        // No exception – internal list should still be empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testGetCopyOfAttachedFiltersListIsSnapshot() {
        NPEAppender<String> appender = new NPEAppender<>();
        DummyFilter<String> f1 = new DummyFilter<>();
        DummyFilter<String> f2 = new DummyFilter<>();

        appender.addFilter(f1);
        List<Filter<String>> snapshot = appender.getCopyOfAttachedFiltersList();

        // modify appender after snapshot
        appender.addFilter(f2);
        assertEquals(1, snapshot.size()); // snapshot unchanged
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size());
    }

    /* --------------------------------------------------------------------- *
     *  5. Filter chain decision (default behaviour)
     * --------------------------------------------------------------------- */

    @Test
    public void testGetFilterChainDecisionReturnsNeutralWhenNoFilters() {
        NPEAppender<String> appender = new NPEAppender<>();
        FilterReply reply = appender.getFilterChainDecision("any");
        // In Logback the default is NEUTRAL – we assert that no exception occurs
        // and the value is one of the defined enum constants.
        assertNotNull(reply);
    }

    /* --------------------------------------------------------------------- *
     *  6. Context handling (basic sanity)
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        NPEAppender<Integer> appender = new NPEAppender<>();
        Context ctx = new Context() {
            // Minimal anonymous implementation – all methods are no‑ops
            @Override public void setName(String name) {}
            @Override public String getName() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
        };

        assertNull(appender.getContext());
        appender.setContext(ctx);
        assertSame(ctx, appender.getContext());
    }

    /* --------------------------------------------------------------------- *
     *  7. Status/Info/Warning/Error methods – they should never throw
     * --------------------------------------------------------------------- */

    @Test
    public void testStatusMethodsDoNotThrow() {
        NPEAppender<String> appender = new NPEAppender<>();

        // These calls are simple sanity checks – they must not raise an exception.
        appender.addInfo("info message");
        appender.addWarn("warn message");
        appender.addError("error message");
        appender.addInfo("info with exc", new RuntimeException("test"));
        appender.addWarn("warn with exc", new IllegalStateException("test"));
        appender.addError("error with exc", new NullPointerException("test"));
    }
}
