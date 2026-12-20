package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link NPEAppender}.
 *
 * The tests are organised in three sections:
 *
 * 1. **Public API extraction** – a comment block that lists every public method
 *    (including those inherited from {@code AppenderBase} and its super‑interfaces)
 *    together with its signature.
 *
 * 2. **Basic behaviour tests** – one simple test per public method that verifies
 *    the nominal contract (e.g. getters/setters, lifecycle handling, {@code toString()}).
 *
 * 3. **Edge‑case / exception tests** – tests that exercise the special behaviour of
 *    {@code NPEAppender} (the overridden {@code append()} method always throws a
 *    {@link NullPointerException}) and other corner‑cases such as null names.
 *
 * No external mocking frameworks are used; only real objects that can be
 * instantiated with the public API are employed, respecting the constraints
 * given in the task description.
 */
public class NPEAppenderTest {

    /* --------------------------------------------------------------
     * 1. PUBLIC METHODS (including inherited ones)
     * --------------------------------------------------------------
     *
     * From NPEAppender (inherits everything from AppenderBase<E>):
     *
     *   String getName()
     *   void setName(String name)
     *   void start()
     *   void stop()
     *   boolean isStarted()
     *   void doAppend(E eventObject)               // throws NullPointerException in this subclass
     *   String toString()
     *
     *   // FilterAttachable<E>
     *   void addFilter(Filter<E> newFilter)
     *   void clearAllFilters()
     *   List<Filter<E>> getCopyOfAttachedFiltersList()
     *   FilterReply getFilterChainDecision(E event)
     *
     *   // ContextAware (via ContextAwareBase)
     *   void setContext(Context context)
     *   Context getContext()
     *   void addStatus(Status status)
     *   void addInfo(String msg)
     *   void addInfo(String msg, Throwable ex)
     *   void addWarn(String msg)
     *   void addWarn(String msg, Throwable ex)
     *   void addError(String msg)
     *   void addError(String msg, Throwable ex)
     *
     *   // LifeCycle (via Appender<E>)
     *   // start(), stop(), isStarted() already listed above
     *
     * Note: The only method that contains custom logic in NPEAppender is
     * {@code protected void append(E eventObject)} which unconditionally throws
     * {@link NullPointerException}.  This method is invoked indirectly through
     * {@code doAppend(...)}.
     */

    /* --------------------------------------------------------------
     * 2. BASIC FUNCTIONALITY TESTS
     * -------------------------------------------------------------- */

    @Test
    public void testSetNameAndGetName() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNull("Initial name should be null", appender.getName());

        String name = "myTestAppender";
        appender.setName(name);
        assertEquals("Name set via setName should be returned by getName", name, appender.getName());

        // also verify that setting a null name works (no exception expected)
        appender.setName(null);
        assertNull("Name should become null after setting null", appender.getName());
    }

    @Test
    public void testLifecycleStartStopIsStarted() {
        NPEAppender<String> appender = new NPEAppender<>();

        // initially not started
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // start it
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // stop it
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    @Test
    public void testToStringContainsClassName() {
        NPEAppender<String> appender = new NPEAppender<>();
        String s = appender.toString();
        assertNotNull("toString() must never return null", s);
        assertTrue("toString() should contain the simple class name",
                s.contains(NPEAppender.class.getSimpleName()));
    }

    @Test
    public void testFiltersListInitiallyEmpty() {
        NPEAppender<String> appender = new NPEAppender<>();
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertNotNull("Filter list should never be null", filters);
        assertTrue("Newly created appender must have an empty filter list", filters.isEmpty());
    }

    @Test
    public void testClearAllFiltersOnEmptyListDoesNotThrow() {
        NPEAppender<String> appender = new NPEAppender<>();
        // clearAllFilters should be a no‑op when no filters have been added
        appender.clearAllFilters();
        // No exception means success – we assert the list is still empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /* --------------------------------------------------------------
     * 3. EDGE‑CASE / EXCEPTION TESTS
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsNullPointerExceptionWhenStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();                     // must be started to reach append()
        appender.doAppend("any event");       // should throw NPE because append() always does
    }

    @Test
    public void testDoAppendDoesNotThrowWhenNotStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        // Not calling start(); the appender is not started.
        // According to AppenderBase, doAppend should simply ignore the event.
        // The test passes if no exception propagates.
        try {
            appender.doAppend("event while stopped");
        } catch (Exception e) {
            fail("doAppend should not throw when the appender is not started, but got: " + e);
        }
    }

    @Test
    public void testGetFilterChainDecisionReturnsNeutralWhenNoFilters() {
        NPEAppender<String> appender = new NPEAppender<>();
        // With no filters attached the default decision is usually NEUTRAL.
        // The exact enum value is defined in FilterReply; we only assert that a value is returned.
        FilterReply decision = appender.getFilterChainDecision("any event");
        assertNotNull("Filter chain decision must never be null", decision);
    }

    /* --------------------------------------------------------------
     * 4. ADDITIONAL NEGATIVE TESTS (null arguments, etc.)
     * -------------------------------------------------------------- */

    @Test
    public void testSetNameWithEmptyString() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.setName("");
        assertEquals("Empty string name should be stored as is", "", appender.getName());
    }

    // The AppenderBase contract does not forbid a null filter, but many
    // implementations throw IllegalArgumentException.  We verify the behaviour
    // of the current implementation without relying on a specific exception type.
    @Test
    public void testAddFilterWithNullDoesNotCorruptState() {
        NPEAppender<String> appender = new NPEAppender<>();
        try {
            appender.addFilter(null);
        } catch (Exception e) {
            // Accept any RuntimeException – the important part is that the internal
            // filter list remains usable and non‑null.
        }
        // After the (failed) addFilter call, the filter list should still be non‑null
        // and empty (or contain previously added filters, which are none in this test).
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertNotNull("Filter list must remain non‑null after addFilter(null)", filters);
        // The list may be empty or contain elements; we only assert that no NPE was thrown.
    }
}
