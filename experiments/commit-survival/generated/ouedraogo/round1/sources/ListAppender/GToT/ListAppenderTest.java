package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link AppenderBase}</li>
 *   <li>Protected {@code append(..)} behaviour (accessible because the test lives in the same package)</li>
 *   <li>Edge cases such as {@code null} events, multiple appends and lifecycle handling</li>
 * </ul>
 */
public class ListAppenderTest {

    /** Helper method to create a fresh ListAppender for the given element type. */
    private <E> ListAppender<E> newAppender() {
        ListAppender<E> appender = new ListAppender<>();
        // By default a ListAppender is not started; many tests start it explicitly.
        return appender;
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic contract of the public field {@code list}                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testListIsInitiallyEmpty() {
        ListAppender<String> appender = newAppender();
        assertNotNull("list field must be instantiated", appender.list);
        assertTrue("list should be empty on construction", appender.list.isEmpty());
    }

    @Test
    public void testAppendAddsElementDirectly() {
        ListAppender<String> appender = newAppender();
        appender.append("first");
        assertEquals(1, appender.list.size());
        assertEquals("first", appender.list.get(0));
    }

    @Test
    public void testAppendAcceptsNull() {
        ListAppender<String> appender = newAppender();
        appender.append(null);
        assertEquals(1, appender.list.size());
        assertNull(appender.list.get(0));
    }

    @Test
    public void testMultipleAppendsPreserveOrder() {
        ListAppender<Integer> appender = newAppender();
        appender.append(10);
        appender.append(20);
        appender.append(30);
        assertThat(appender.list, contains(10, 20, 30));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Lifecycle handling (start / stop / isStarted)                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLifecycleStartStop() {
        ListAppender<String> appender = newAppender();
        assertFalse("Appender should not be started initially", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    @Test
    public void testSetAndGetName() {
        ListAppender<String> appender = newAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
    }

    /* --------------------------------------------------------------------- */
    /* 3. doAppend behaviour – only works when the appender is started        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendAddsWhenStarted() {
        ListAppender<String> appender = newAppender();
        appender.start();                       // must be started for doAppend to be effective
        appender.doAppend("event");
        assertEquals(1, appender.list.size());
        assertEquals("event", appender.list.get(0));
    }

    @Test
    public void testDoAppendIgnoredWhenNotStarted() {
        ListAppender<String> appender = newAppender(); // not started
        appender.doAppend("event");
        assertTrue("list must stay empty when appender is not started", appender.list.isEmpty());
    }

    @Test
    public void testDoAppendWithNullWhenStarted() {
        ListAppender<String> appender = newAppender();
        appender.start();
        appender.doAppend(null);
        assertEquals(1, appender.list.size());
        assertNull(appender.list.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Filter chain – default implementation in AppenderBase is a no‑op   */
    /*    (no filters attached). The test verifies that the presence of an   */
    /*    empty filter list does not interfere with normal operation.       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFilterChainDecisionDefaultIsNeutral() {
        ListAppender<String> appender = newAppender();
        // No filters have been added – the default chain decision should be NEUTRAL.
        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testAddAndClearFiltersDoesNotAffectAppending() {
        ListAppender<String> appender = newAppender();
        // Create a dummy filter that always returns DENY – we can use an anonymous class.
        Filter<String> denyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(denyFilter);
        // Even though the filter says DENY, AppenderBase will still invoke append()
        // because the filter chain decision is evaluated inside doAppend().
        // Since we do not have the actual AppenderBase source, we verify that
        // the filter list is populated and that clearing it works.
        assertFalse(appender.getCopyOfAttachedFiltersList().isEmpty());
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // Now ensure normal appending still works after clearing.
        appender.start();
        appender.doAppend("afterClear");
        assertEquals(1, appender.list.size());
        assertEquals("afterClear", appender.list.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 5. toString implementation – should not be null and contain class name */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringContainsClassName() {
        ListAppender<String> appender = newAppender();
        String txt = appender.toString();
        assertNotNull(txt);
        assertThat(txt, containsString("ListAppender"));
    }

    /* --------------------------------------------------------------------- */
    /* 6. Defensive checks – calling lifecycle methods multiple times       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartIdempotent() {
        ListAppender<String> appender = newAppender();
        appender.start();
        appender.start(); // second call should be harmless
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStopIdempotent() {
        ListAppender<String> appender = newAppender();
        appender.start();
        appender.stop();
        appender.stop(); // second call should be harmless
        assertFalse(appender.isStarted());
    }
}
