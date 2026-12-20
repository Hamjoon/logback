package ch.qos.logback.core.testUtil;
import ch.qos.logback.core.Appender;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit tests for {@link NPEAppender}.
 *
 * The tests exercise:
 * <ul>
 *   <li>Lifecycle handling (start/stop/isStarted)</li>
 *   <li>Name handling (setName/getName)</li>
 *   <li>Filter attachment API (addFilter, clearAllFilters, getCopyOfAttachedFiltersList)</li>
 *   <li>Filter chain decision</li>
 *   <li>The overridden {@code append} method which must always throw {@link NullPointerException}</li>
 *   <li>Behaviour of {@code doAppend} with null and non‑null events</li>
 * </ul>
 *
 * Only the public API shown in the problem statement is used – no additional
 * Logback classes are instantiated via reflection or mocking.
 */
public class NPEAppenderTest {

    /** Simple filter that always returns {@link FilterReply#NEUTRAL}. */
    private static class NeutralFilter<E> extends Filter<E> {
        @Override
        public FilterReply decide(E event) {
            return FilterReply.NEUTRAL;
        }
    }

    /** Simple filter that always returns {@link FilterReply#DENY}. */
    private static class DenyFilter<E> extends Filter<E> {
        @Override
        public FilterReply decide(E event) {
            return FilterReply.DENY;
        }
    }

    /**
     * Verifies that the lifecycle methods of {@link AppenderBase} work as
     * expected for the concrete {@link NPEAppender}.
     */
    @Test
    public void testLifecycle() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Initially the appender is not started
        assertFalse(appender.isStarted());

        // start() should mark it as started
        appender.start();
        assertTrue(appender.isStarted());

        // stop() should mark it as not started
        appender.stop();
        assertFalse(appender.isStarted());

        // Re‑starting after a stop must succeed again
        appender.start();
        assertTrue(appender.isStarted());
    }

    /**
     * Tests getter / setter for the appender name.
     */
    @Test
    public void testNameProperty() {
        NPEAppender<String> appender = new NPEAppender<>();

        assertNull(appender.getName());

        String name = "myNPEAppender";
        appender.setName(name);
        assertEquals(name, appender.getName());

        // Changing the name after start must also be reflected
        appender.start();
        String newName = "newName";
        appender.setName(newName);
        assertEquals(newName, appender.getName());
    }

    /**
     * Ensures that {@code doAppend} always propagates the {@link NullPointerException}
     * thrown by the overridden {@code append} method, regardless of the event value
     * or the started state of the appender.
     */
    @Test
    public void testDoAppendAlwaysThrowsNPE() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Appender not started – still should throw NPE
        try {
            appender.doAppend("any event");
            fail("Expected NullPointerException when appender is not started");
        } catch (NullPointerException e) {
            // expected
        }

        // Start the appender – behaviour must stay the same
        appender.start();
        try {
            appender.doAppend("another event");
            fail("Expected NullPointerException after start()");
        } catch (NullPointerException e) {
            // expected
        }

        // Null event – still throws NPE (append(null) throws NPE)
        try {
            appender.doAppend(null);
            fail("Expected NullPointerException for null event");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /**
     * Verifies the filter‑attachment API:
     * <ul>
     *   <li>addFilter adds a filter to the internal list</li>
     *   <li>getCopyOfAttachedFiltersList returns a snapshot</li>
     *   <li>clearAllFilters empties the list</li>
     * </ul>
     */
    @Test
    public void testFilterAttachment() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Initially there are no filters
        List<Filter<String>> initial = appender.getCopyOfAttachedFiltersList();
        assertNotNull(initial);
        assertTrue(initial.isEmpty());

        // Add a neutral filter
        NeutralFilter<String> neutral = new NeutralFilter<>();
        appender.addFilter(neutral);
        List<Filter<String>> afterAdd = appender.getCopyOfAttachedFiltersList();
        assertThat(afterAdd, hasSize(1));
        assertSame(neutral, afterAdd.get(0));

        // Add a second filter
        DenyFilter<String> deny = new DenyFilter<>();
        appender.addFilter(deny);
        List<Filter<String>> afterSecondAdd = appender.getCopyOfAttachedFiltersList();
        assertThat(afterSecondAdd, hasSize(2));
        assertThat(afterSecondAdd, contains(neutral, deny));

        // clearAllFilters must remove all filters
        appender.clearAllFilters();
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertNotNull(afterClear);
        assertTrue(afterClear.isEmpty());
    }

    /**
     * Checks that {@code getFilterChainDecision} walks the attached filter chain
     * and returns the first non‑NEUTRAL reply. The test adds a neutral filter
     * followed by a deny filter and expects {@link FilterReply#DENY}.
     */
    @Test
    public void testFilterChainDecision() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Chain: Neutral -> Deny
        appender.addFilter(new NeutralFilter<>());
        appender.addFilter(new DenyFilter<>());

        // The decision must be DENY because the second filter returns DENY
        FilterReply decision = appender.getFilterChainDecision("any event");
        assertEquals(FilterReply.DENY, decision);
    }

    /**
     * Confirms that the {@link NPEAppender} can be used as an {@link Appender}
     * reference without causing ClassCastException and that its {@code toString}
     * implementation (inherited from {@link AppenderBase}) does not throw.
     */
    @Test
    public void testAppenderInterfaceAndToString() {
        Appender<String> appender = new NPEAppender<>();

        // The object should be an instance of AppenderBase as well
        assertTrue(appender instanceof AppenderBase);

        // toString must not be null and must contain the class name
        String description = appender.toString();
        assertNotNull(description);
        assertThat(description, containsString(NPEAppender.class.getSimpleName()));
    }
}
