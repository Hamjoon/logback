package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link NPEAppender}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Lifecycle handling (start/stop/isStarted)</li>
 *   <li>Name handling (setName / getName)</li>
 *   <li>String representation</li>
 *   <li>Behaviour of {@link AppenderBase#doAppend(Object)} when the appender is started
 *       (the overridden {@code append} method always throws {@link NullPointerException})</li>
 *   <li>Behaviour of {@code doAppend} when the appender is <em>not</em> started (should not
 *       invoke {@code append} and therefore must not throw the NPE)</li>
 *   <li>Edge cases such as setting a {@code null} name.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used; all objects are real instances created
 * via their public constructors.</p>
 */
public class NPEAppenderTest {

    /**
     * Verify that {@code setName} and {@code getName} work as a simple
     * bean property.
     */
    @Test
    public void testSetAndGetName() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNull("Initial name must be null", appender.getName());

        String testName = "myNPEAppender";
        appender.setName(testName);
        assertEquals("Name should be stored and returned", testName, appender.getName());

        // Setting null again should be allowed and result in a null name.
        appender.setName(null);
        assertNull("Name should become null after setting null", appender.getName());
    }

    /**
     * Verify that the lifecycle methods correctly toggle the started flag.
     */
    @Test
    public void testStartStopLifecycle() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Initially not started
        assertFalse("Appender must be stopped initially", appender.isStarted());

        // Start once
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Starting again must keep it started (no side‑effects)
        appender.start();
        assertTrue("Appender must stay started after a second start()", appender.isStarted());

        // Stop
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // Stopping again must keep it stopped
        appender.stop();
        assertFalse("Appender must stay stopped after a second stop()", appender.isStarted());
    }

    /**
     * Ensure that {@code toString()} contains the class name and, if set,
     * the appender name. This is the default implementation provided by
     * {@link ContextAwareBase}, but we verify it explicitly.
     */
    @Test
    public void testToStringContainsName() {
        NPEAppender<String> appender = new NPEAppender<>();
        String defaultString = appender.toString();
        assertThat("toString should contain the simple class name",
                defaultString, Matchers.containsString(NPEAppender.class.getSimpleName()));

        // When a name is set, it should appear in the string
        String name = "testAppender";
        appender.setName(name);
        String withName = appender.toString();
        assertThat("toString should contain the configured name", withName, Matchers.containsString(name));
    }

    /**
     * When the appender is started, a call to {@code doAppend} must delegate
     * to the overridden {@code append} method, which always throws a
     * {@link NullPointerException}. The test therefore expects that exception.
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsWhenStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();               // put appender into the "started" state
        assertTrue("Appender must be started before invoking doAppend()", appender.isStarted());

        // The overridden append method throws NPE, so doAppend must propagate it.
        appender.doAppend("any event");
    }

    /**
     * When the appender has **not** been started, {@code doAppend} must *not*
     * invoke the {@code append} method. Consequently, no {@link NullPointerException}
     * should be thrown. The Logback implementation simply returns early after
     * logging a warning; we verify the absence of the exception.
     */
    @Test
    public void testDoAppendNoExceptionWhenNotStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertFalse("Appender must be stopped initially", appender.isStarted());

        // No exception should be thrown even though the concrete append would
        // throw NPE if it were called.
        try {
            appender.doAppend("event while stopped");
        } catch (Exception e) {
            fail("doAppend should not throw any exception when the appender is not started, but got: " + e);
        }
    }

    /**
     * Verify that the filter‑related methods inherited from {@link AppenderBase}
     * behave as documented for a freshly created instance:
     * <ul>
     *   <li>Initially the filter list is empty.</li>
     *   <li>After adding a filter, the list contains exactly that filter.</li>
     *   <li>Calling {@code clearAllFilters()} empties the list again.</li>
     * </ul>
     *
     * <p>Because {@code Filter} is abstract, we provide a minimal concrete
     * subclass that always returns {@link FilterReply#NEUTRAL}.</p>
     */
    @Test
    public void testFilterAttachment() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Initially no filters
        assertTrue("Filter list must be empty initially", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Create a simple filter
        Filter<String> alwaysNeutral = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Add the filter and verify presence
        appender.addFilter(alwaysNeutral);
        assertEquals("Filter list should contain exactly one filter after addition",
                1, appender.getCopyOfAttachedFiltersList().size());
        assertSame("The added filter must be the same instance retrieved",
                alwaysNeutral, appender.getCopyOfAttachedFiltersList().get(0));

        // Clear filters and verify emptiness again
        appender.clearAllFilters();
        assertTrue("Filter list must be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /**
     * Verify that the default filter chain decision for an event is {@link FilterReply#NEUTRAL}
     * when no filters are attached.
     */
    @Test
    public void testDefaultFilterChainDecision() {
        NPEAppender<String> appender = new NPEAppender<>();
        // No filters attached -> decision should be NEUTRAL
        FilterReply decision = appender.getFilterChainDecision("any event");
        assertEquals("Default filter chain decision must be NEUTRAL when no filters are present",
                FilterReply.NEUTRAL, decision);
    }
}
