package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link ListAppender}.
 *
 * The test suite is built in the following steps:
 *
 * 1. List all public methods (including inherited ones) with their signatures.
 * 2. Provide a basic test that verifies the normal behaviour of each method.
 * 3. Identify edge‑case / exception scenarios for each method.
 * 4. Add dedicated tests for those edge cases.
 *
 * All tests use real objects; Mockito is only employed to create a dummy {@link Filter}
 * instance because creating a concrete subclass of the library’s abstract {@code Filter}
 * would violate the “do not subclass library abstractions” rule.
 */
public class ListAppenderTest {

    /** The instance under test – a ListAppender that works with {@link String} events. */
    private ListAppender<String> appender;

    @Before
    public void setUp() {
        appender = new ListAppender<>();
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* ----------------------------------------------------------------------
     *  1. PUBLIC METHODS (including inherited) – signatures
     * ----------------------------------------------------------------------
     *
     * From ListAppender (directly declared):
     *   public List<E> list
     *
     * Inherited from AppenderBase<E> (public):
     *   public String getName()
     *   public synchronized void doAppend(E eventObject) throws LogbackException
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
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS
     * ---------------------------------------------------------------------- */

    /** Test that a newly created appender has an empty list. */
    @Test
    public void testInitialListIsEmpty() {
        assertTrue("List should be empty on construction", appender.list.isEmpty());
    }

    /** Test that {@code setName} / {@code getName} work as expected. */
    @Test
    public void testSetAndGetName() {
        String name = "myListAppender";
        appender.setName(name);
        assertEquals(name, appender.getName());
    }

    /** Test that {@code start}, {@code isStarted} and {@code stop} behave correctly. */
    @Test
    public void testLifecycleMethods() {
        assertFalse("Appender should not be started before start()", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    /** Test that {@code doAppend} adds an event to the internal list when started. */
    @Test
    public void testDoAppendAddsEventWhenStarted() throws LogbackException {
        appender.start();
        String event = "event-1";
        appender.doAppend(event);
        assertEquals(1, appender.list.size());
        assertEquals(event, appender.list.get(0));
    }

    /** Test that {@code toString} does not return null. */
    @Test
    public void testToStringNotNull() {
        assertNotNull("toString() must not return null", appender.toString());
    }

    /** Test filter handling – adding, retrieving and clearing filters. */
    @Test
    public void testFilterManagement() {
        // Create a dummy filter using Mockito (no need to implement the abstract methods).
        @SuppressWarnings("unchecked")
        Filter<String> dummyFilter = Mockito.mock(Filter.class);

        // Initially the filter list should be empty.
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // Add a filter and verify it appears in the copy.
        appender.addFilter(dummyFilter);
        assertThat(appender.getCopyOfAttachedFiltersList(), hasSize(1));
        assertSame(dummyFilter, appender.getCopyOfAttachedFiltersList().get(0));

        // Clear all filters and verify the list is empty again.
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /** Test that {@code getFilterChainDecision} returns a non‑null {@link FilterReply}. */
    @Test
    public void testGetFilterChainDecision() {
        // With no filters attached the default decision is typically NEUTRAL.
        // We only assert that a decision is returned and it is not null.
        FilterReply decision = appender.getFilterChainDecision("any-event");
        assertNotNull("Filter chain decision should never be null", decision);
    }

    /* ----------------------------------------------------------------------
     *  3. EDGE CASE / EXCEPTION SCENARIOS
     * ---------------------------------------------------------------------- */

    /** doAppend should **not** add events when the appender is not started. */
    @Test
    public void testDoAppendWhenNotStartedDoesNotAdd() throws LogbackException {
        assertFalse(appender.isStarted());
        String event = "should-not-be-added";

        // According to AppenderBase contract, doAppend silently discards the event
        // when the appender is not started. We verify that the internal list stays empty.
        appender.doAppend(event);
        assertTrue("List must stay empty when appender is not started", appender.list.isEmpty());
    }

    /** doAppend after the appender has been stopped should also be ignored. */
    @Test
    public void testDoAppendAfterStopIsIgnored() throws LogbackException {
        appender.start();
        appender.stop();
        assertFalse(appender.isStarted());

        String event = "ignored-event";
        appender.doAppend(event);
        assertTrue("List must stay empty after stop()", appender.list.isEmpty());
    }

    /** Setting the name to null should be allowed (the underlying implementation permits it). */
    @Test
    public void testSetNameToNull() {
        appender.setName(null);
        assertNull("Name should be null after setting it to null", appender.getName());
    }

    /** Adding a null filter should be tolerated without throwing an exception. */
    @Test
    public void testAddNullFilter() {
        // The contract of AppenderBase does not forbid null, but many implementations ignore it.
        // The test simply ensures that a NullPointerException is **not** thrown.
        try {
            appender.addFilter(null);
        } catch (Exception e) {
            fail("addFilter(null) should not throw an exception, but threw: " + e);
        }

        // The internal filter list should remain unchanged (still empty).
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /** Verify that calling clearAllFilters on an already empty filter list is safe. */
    @Test
    public void testClearAllFiltersWhenEmpty() {
        // No filters have been added yet.
        appender.clearAllFilters(); // should not throw
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  4. COMBINED TESTS (multiple operations together)
     * ---------------------------------------------------------------------- */

    /** Full workflow: start → add filter → append events → stop → verify final state. */
    @Test
    public void testFullWorkflow() throws LogbackException {
        // 1. start the appender
        appender.start();
        assertTrue(appender.isStarted());

        // 2. add a dummy filter
        @SuppressWarnings("unchecked")
        Filter<String> filter = Mockito.mock(Filter.class);
        appender.addFilter(filter);
        assertThat(appender.getCopyOfAttachedFiltersList(), hasSize(1));

        // 3. append a few events
        appender.doAppend("first");
        appender.doAppend("second");
        assertEquals(2, appender.list.size());

        // 4. stop the appender
        appender.stop();
        assertFalse(appender.isStarted());

        // 5. further appends are ignored
        appender.doAppend("third");
        assertEquals("No new events should be recorded after stop()", 2, appender.list.size());

        // 6. clear filters and verify empty filter list
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
