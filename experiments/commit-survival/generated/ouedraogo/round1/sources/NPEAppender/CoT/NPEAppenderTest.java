package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link NPEAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link AppenderBase} (name handling,
 *       life‑cycle, filter management, etc.).</li>
 *   <li>Behaviour of {@code doAppend} – the only method that actually contains
 *       logic in {@code NPEAppender} (it delegates to {@code append} which
 *       deliberately throws {@link NullPointerException}).</li>
 *   <li>Edge‑case and exceptional scenarios such as appending {@code null},
 *       invoking {@code doAppend} before the appender is started, and handling
 *       of {@code null} names.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete classes that are
 * part of the public API are instantiated.  A minimal concrete {@code Filter}
 * implementation is provided for filter‑related tests.
 */
public class NPEAppenderTest {

    /** Helper filter that always returns {@link FilterReply#NEUTRAL}. */
    private static class NeutralFilter<E> extends Filter<E> {
        @Override
        public FilterReply decide(E event) {
            return FilterReply.NEUTRAL;
        }
    }

    /** Simple event object used for generic type <E>. */
    private static final String SIMPLE_EVENT = "test-event";

    /** -------------------------------------------------------------------- *
     *  1.  Public API – name handling
     *  -------------------------------------------------------------------- */
    @Test
    public void testSetAndGetName_normal() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
    }

    @Test
    public void testSetName_null_isAllowed() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.setName(null);
        assertNull(appender.getName());
    }

    @Test
    public void testSetName_emptyString() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.setName("");
        assertEquals("", appender.getName());
    }

    /** -------------------------------------------------------------------- *
     *  2.  Life‑cycle methods
     *  -------------------------------------------------------------------- */
    @Test
    public void testStartAndIsStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertFalse(appender.isStarted());
        appender.start();
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStopAndIsStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /** -------------------------------------------------------------------- *
     *  3.  Filter management
     *  -------------------------------------------------------------------- */
    @Test
    public void testAddAndRetrieveFilters() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        Filter<String> filter = new NeutralFilter<>();
        appender.addFilter(filter);

        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, filters.size());
        assertSame(filter, filters.get(0));
    }

    @Test
    public void testClearAllFilters() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.addFilter(new NeutralFilter<>());
        assertFalse(appender.getCopyOfAttachedFiltersList().isEmpty());

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testGetFilterChainDecision_returnsNonNull() {
        NPEAppender<String> appender = new NPEAppender<>();
        // With no filters the default decision should be NEUTRAL (or at least non‑null)
        FilterReply decision = appender.getFilterChainDecision(SIMPLE_EVENT);
        assertNotNull(decision);
    }

    /** -------------------------------------------------------------------- *
     *  4.  Context handling (inherited from ContextAwareBase)
     *  -------------------------------------------------------------------- */
    @Test
    public void testSetAndGetContext() {
        NPEAppender<String> appender = new NPEAppender<>();
        Context ctx = new ContextBase();   // ContextBase is a concrete implementation of Context
        appender.setContext(ctx);
        assertSame(ctx, appender.getContext());
    }

    /** -------------------------------------------------------------------- *
     *  5.  Core behaviour – doAppend delegating to append()
     *  -------------------------------------------------------------------- */

    // 5.1  Append after the appender is started – should always throw NPE
    @Test(expected = NullPointerException.class)
    public void testDoAppend_afterStart_throwsNPE_withNonNullEvent() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();                     // make the appender started
        appender.doAppend(SIMPLE_EVENT);      // triggers append → NPE
    }

    @Test(expected = NullPointerException.class)
    public void testDoAppend_afterStart_throwsNPE_withNullEvent() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();
        appender.doAppend(null);              // even a null event triggers NPE
    }

    // 5.2  Append before the appender is started – AppenderBase ignores the call,
    //      therefore no NullPointerException should be thrown.
    @Test
    public void testDoAppend_beforeStart_doesNotThrow() {
        NPEAppender<String> appender = new NPEAppender<>();
        // appender is *not* started here
        try {
            appender.doAppend(SIMPLE_EVENT);
        } catch (NullPointerException npe) {
            fail("AppenderBase should ignore doAppend when not started, but NPE was thrown.");
        }
    }

    /** -------------------------------------------------------------------- *
     *  6.  toString() – should return a non‑null representation
     *  -------------------------------------------------------------------- */
    @Test
    public void testToString_notNull() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNotNull(appender.toString());
    }

    /** -------------------------------------------------------------------- *
     *  7.  StatusManager access (inherited from ContextAwareBase)
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetStatusManager_notNull() {
        NPEAppender<String> appender = new NPEAppender<>();
        StatusManager sm = appender.getStatusManager();
        assertNotNull(sm);
    }
}

/**
 * Minimal concrete implementation of {@link Context} required for the
 * {@code testSetAndGetContext} test above.  The real Logback library provides
 * {@code ch.qos.logback.core.ContextBase}; however, to keep the test
 * self‑contained and independent of additional classes, a tiny stub is used.
 */
class ContextBase implements Context {
    // All methods of Context are left with empty bodies because the test only
    // verifies that the same instance that was set can be retrieved.
    @Override public void start() {}
    @Override public void stop() {}
    @Override public boolean isStarted() { return true; }
    @Override public void setName(String name) {}
    @Override public String getName() { return null; }
    @Override public void addObject(String key, Object value) {}
    @Override public Object getObject(String key) { return null; }
    @Override public void putObject(String key, Object value) {}
    @Override public void removeObject(String key) {}
    @Override public void addInstanceListener(Object listener) {}
    @Override public void removeInstanceListener(Object listener) {}
}
