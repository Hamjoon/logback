package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link ListAppender}.
 *
 * The tests are organised in three sections:
 *
 * 1. **Public API extraction** – a comment that lists every public method (including the
 *    inherited ones) together with its signature.
 *
 * 2. **Basic functionality tests** – one test per method that verifies the normal,
 *    expected behaviour.
 *
 * 3. **Edge‑case / exception tests** – additional tests that target boundary conditions,
 *    null handling and life‑cycle interactions.
 *
 * The test class does **not** use mocking for any Logback types (as required) and only
 * relies on the constructors and methods that are part of the supplied source code.
 */
public class ListAppenderTest {

    /* ---------------------------------------------------------------------- *
     * 1. Public methods of ListAppender (including inherited methods)         *
     * ---------------------------------------------------------------------- *
     *
     *   // from ListAppender itself
     *   public List<E> list                     // field (directly accessible)
     *
     *   // inherited from AppenderBase<E>
     *   public String getName()
     *   public synchronized void doAppend(E eventObject) throws LogbackException
     *   protected abstract void append(E eventObject)          // implemented in ListAppender
     *   public void setName(String name)
     *   public void start()
     *   public void stop()
     *   public boolean isStarted()
     *   public String toString()
     *   public void addFilter(Filter<E> newFilter)
     *   public void clearAllFilters()
     *   public List<Filter<E>> getCopyOfAttachedFiltersList()
     *   public FilterReply getFilterChainDecision(E event)
     *
     *   // (other inherited methods from ContextAwareBase, LifeCycle, etc. are
     *   //   already covered by the signatures above)
     */

    /* ---------------------------------------------------------------------- *
     * 2. Basic functionality tests                                           *
     * ---------------------------------------------------------------------- */

    /** Verify that a newly created ListAppender has an empty internal list. */
    @Test
    public void testInitialListIsEmpty() {
        ListAppender<String> appender = new ListAppender<>();
        assertNotNull("list field should be instantiated", appender.list);
        assertTrue("list should be empty initially", appender.list.isEmpty());
    }

    /** The default name of a newly constructed appender is null. */
    @Test
    public void testDefaultNameIsNull() {
        ListAppender<String> appender = new ListAppender<>();
        assertNull("default name should be null", appender.getName());
    }

    /** Setting and then getting the name works as expected. */
    @Test
    public void testSetAndGetName() {
        ListAppender<String> appender = new ListAppender<>();
        String testName = "myListAppender";
        appender.setName(testName);
        assertEquals(testName, appender.getName());
    }

    /** Starting an appender changes its life‑cycle state to started. */
    @Test
    public void testStartChangesState() {
        ListAppender<String> appender = new ListAppender<>();
        assertFalse("should be not started before start()", appender.isStarted());
        appender.start();
        assertTrue("should be started after start()", appender.isStarted());
    }

    /** Stopping an appender changes its life‑cycle state to not started. */
    @Test
    public void testStopChangesState() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse("should be not started after stop()", appender.isStarted());
    }

    /** {@code doAppend} adds the supplied event to the internal list when the appender is started. */
    @Test
    public void testDoAppendAddsElementWhenStarted() throws LogbackException {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        String msg = "first event";
        appender.doAppend(msg);
        assertEquals(1, appender.list.size());
        assertEquals(msg, appender.list.get(0));
    }

    /** {@code doAppend} should also accept {@code null} as an event (the list will contain a null entry). */
    @Test
    public void testDoAppendAcceptsNullEvent() throws LogbackException {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        appender.doAppend(null);
        assertEquals(1, appender.list.size());
        assertNull(appender.list.get(0));
    }

    /** When the appender is stopped, {@code doAppend} must not add new elements. */
    @Test
    public void testDoAppendAfterStopDoesNotAdd() throws LogbackException {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        appender.doAppend("before stop");
        appender.stop();
        appender.doAppend("after stop");
        // only the first event should be present
        assertEquals(1, appender.list.size());
        assertEquals("before stop", appender.list.get(0));
    }

    /** {@code toString()} must return a non‑null string that contains the appender name (if set). */
    @Test
    public void testToStringContainsName() {
        ListAppender<String> appender = new ListAppender<>();
        String name = "testAppender";
        appender.setName(name);
        String result = appender.toString();
        assertNotNull("toString() must not return null", result);
        assertThat(result, containsString(name));
    }

    /** The filter list is initially empty; {@code getCopyOfAttachedFiltersList} returns a mutable copy. */
    @Test
    public void testFilterListInitiallyEmpty() {
        ListAppender<String> appender = new ListAppender<>();
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertNotNull(filters);
        assertTrue("filter list should be empty initially", filters.isEmpty());

        // modifying the returned list must not affect the appender's internal list
        filters.add(new DummyFilter<>());
        assertTrue("internal filter list must stay unchanged", appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /** Adding a filter and then clearing all filters works without throwing. */
    @Test
    public void testAddAndClearFilters() {
        ListAppender<String> appender = new ListAppender<>();
        DummyFilter<String> filter = new DummyFilter<>();
        appender.addFilter(filter);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size());

        appender.clearAllFilters();
        assertTrue("filter list should be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /** {@code getFilterChainDecision} returns {@link FilterReply#NEUTRAL} when no filters are attached. */
    @Test
    public void testFilterChainDecisionWithNoFilters() {
        ListAppender<String> appender = new ListAppender<>();
        FilterReply decision = appender.getFilterChainDecision("any event");
        // The default behaviour of AppenderBase is to return NEUTRAL when there are no filters.
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    /* ---------------------------------------------------------------------- *
     * 3. Edge‑case / exception tests                                         *
     * ---------------------------------------------------------------------- */

    /** Calling {@code setName(null)} should set the name to {@code null} without throwing. */
    @Test
    public void testSetNameWithNull() {
        ListAppender<String> appender = new ListAppender<>();
        appender.setName(null);
        assertNull(appender.getName());
    }

    /** Adding a {@code null} filter should throw a {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testAddNullFilterThrows() {
        ListAppender<String> appender = new ListAppender<>();
        appender.addFilter(null); // expected NPE according to AppenderBase contract
    }

    /** {@code doAppend} invoked before {@code start()} should not add the event (AppenderBase ignores it). */
    @Test
    public void testDoAppendBeforeStartIsIgnored() throws LogbackException {
        ListAppender<String> appender = new ListAppender<>();
        // appender is not started yet
        appender.doAppend("event");
        assertTrue("list must stay empty when doAppend is called before start()", appender.list.isEmpty());
    }

    /** Re‑starting an already started appender must keep it in the started state without side effects. */
    @Test
    public void testStartWhenAlreadyStarted() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        assertTrue(appender.isStarted());
        // second start call – should be a no‑op
        appender.start();
        assertTrue(appender.isStarted());
    }

    /** Stopping an already stopped appender must keep it stopped without side effects. */
    @Test
    public void testStopWhenAlreadyStopped() {
        ListAppender<String> appender = new ListAppender<>();
        // ensure it is stopped
        appender.stop();
        assertFalse(appender.isStarted());
        // second stop call – should be a no‑op
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* ---------------------------------------------------------------------- *
     * Helper classes                                                         *
     * ---------------------------------------------------------------------- */

    /**
     * Minimal implementation of {@link Filter} required for the filter‑related tests.
     * All methods delegate to the default behaviour (i.e. {@code NEUTRAL}).
     */
    private static class DummyFilter<E> implements Filter<E> {

        @Override
        public FilterReply decide(E event) {
            return FilterReply.NEUTRAL;
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void setContext(Context context) { }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) { }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }
    }
}
