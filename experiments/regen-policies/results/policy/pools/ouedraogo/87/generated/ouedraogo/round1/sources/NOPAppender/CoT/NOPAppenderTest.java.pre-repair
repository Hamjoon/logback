package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 test suite for {@link NOPAppender}.
 *
 * The test class follows the requested steps:
 *
 * 1. List all public methods (including inherited ones) with their signatures.
 * 2. Provide a basic test for each method that verifies the normal contract.
 * 3. Identify edge‑case / exceptional scenarios and add dedicated tests.
 * 4. Combine everything into a single runnable test file.
 *
 * The NOPAppender does not perform any work in {@code append(E)} – it simply
 * discards the supplied event.  Consequently the tests focus on the
 * lifecycle, name handling, filter handling and the fact that {@code doAppend}
 * never throws, even with {@code null} events.
 */
public class NOPAppenderTest {

    /** --------------------------------------------------------------------
     *  1. PUBLIC METHOD LIST (including inherited members)
     *  --------------------------------------------------------------------
     *
     *  From NOPAppender itself:
     *      protected void append(E eventObject)               // overridden, not public
     *
     *  Inherited from AppenderBase<E> (public):
     *      String getName()
     *      synchronized void doAppend(E eventObject) throws LogbackException
     *      void setName(String name)
     *      void start()
     *      void stop()
     *      boolean isStarted()
     *      String toString()
     *      void addFilter(Filter<E> newFilter)
     *      void clearAllFilters()
     *      List<Filter<E>> getCopyOfAttachedFiltersList()
     *      FilterReply getFilterChainDecision(E event)
     *
     *  (All other methods are either protected, package‑private or come from
     *   Object/ContextAwareBase and are not part of the public API we need to test.)
     */

    /** --------------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS
     *  --------------------------------------------------------------------
     */

    @Test
    public void testLifecycle_startStop_isStarted() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertFalse("Appender should be stopped initially", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    @Test
    public void testStartStopIdempotent() {
        NOPAppender<String> appender = new NOPAppender<>();

        // start twice – should stay started and not throw
        appender.start();
        appender.start();
        assertTrue(appender.isStarted());

        // stop twice – should stay stopped and not throw
        appender.stop();
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testNameHandling() {
        NOPAppender<String> appender = new NOPAppender<>();

        // default name is null
        assertNull(appender.getName());

        // set a regular name
        String name = "myNOP";
        appender.setName(name);
        assertEquals(name, appender.getName());

        // set empty string
        appender.setName("");
        assertEquals("", appender.getName());

        // set null (allowed by the API, should result in null name)
        appender.setName(null);
        assertNull(appender.getName());
    }

    @Test
    public void testDoAppendDoesNotThrowAndDoesNothing() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();                      // must be started for doAppend to be effective
        appender.doAppend("test event");       // should not throw
        appender.doAppend(null);               // null is also accepted – no NPE
        // No observable side‑effects, simply ensure no exception is raised
    }

    @Test
    public void testToStringNotNull() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertNotNull("toString() must never return null", appender.toString());
    }

    @Test
    public void testFilterManagement() {
        NOPAppender<String> appender = new NOPAppender<>();

        // initially there are no filters
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty initially", filters.isEmpty());

        // add a simple filter that always ACCEPTs
        Filter<String> acceptFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.ACCEPT;
            }
        };
        appender.addFilter(acceptFilter);
        filters = appender.getCopyOfAttachedFiltersList();
        assertThat(filters, hasSize(1));
        assertSame(acceptFilter, filters.get(0));

        // clear filters
        appender.clearAllFilters();
        filters = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty after clearAllFilters()", filters.isEmpty());
    }

    @Test
    public void testFilterChainDecision() {
        NOPAppender<String> appender = new NOPAppender<>();

        // No filters → NEUTRAL (the default behaviour of AppenderBase)
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("any event"));

        // Add a DENY filter and check that the decision becomes DENY
        Filter<String> denyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(denyFilter);
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("any event"));

        // Add a second ACCEPT filter – the first matching filter (DENY) wins
        Filter<String> acceptFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.ACCEPT;
            }
        };
        appender.addFilter(acceptFilter);
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("any event"));
    }

    /** --------------------------------------------------------------------
     *  3. EDGE‑CASE & EXCEPTION SCENARIOS
     *  --------------------------------------------------------------------
     *
     *  The NOPAppender itself does not throw any checked exceptions.  The
     *  edge cases we can sensibly verify are:
     *
     *  • Calling doAppend when the appender is not started – the contract of
     *    AppenderBase is to ignore the event (no exception).
     *  • Adding a null filter – the API does not forbid it, but the
     *    underlying implementation of AppenderBase throws an IllegalArgumentException.
     *    We test that behaviour.
     *  • Setting a name containing whitespace or special characters – should be
     *    accepted unchanged.
     */

    @Test
    public void testDoAppendWhenStoppedDoesNotThrow() {
        NOPAppender<String> appender = new NOPAppender<>();
        // appender is not started
        appender.doAppend("event while stopped");   // should be ignored, not throw
        // also with null
        appender.doAppend(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddNullFilterThrowsException() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.addFilter(null);   // AppenderBase validates argument and throws IAE
    }

    @Test
    public void testSetNameWithSpecialCharacters() {
        NOPAppender<String> appender = new NOPAppender<>();
        String specialName = "名前_🚀_!@#";
        appender.setName(specialName);
        assertEquals(specialName, appender.getName());
    }

    /** --------------------------------------------------------------------
     *  4. COMBINED TEST CLASS END
     *  --------------------------------------------------------------------
     */
}
