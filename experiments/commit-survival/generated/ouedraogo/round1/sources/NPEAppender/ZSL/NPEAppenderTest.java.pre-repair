package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAware;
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
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the appender name.</li>
 *   <li>Life‑cycle methods (start, stop, isStarted).</li>
 *   <li>Filter‑related methods inherited from {@link AppenderBase}.</li>
 *   <li>The contract of {@link NPEAppender#append(Object)} – it must always throw {@link NullPointerException}.</li>
 *   <li>Behaviour of {@link AppenderBase#doAppend(Object)} both when the appender is started and when it is not.</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are instantiated directly
 * using public constructors or factory methods that are part of the supplied
 * API.
 */
public class NPEAppenderTest {

    /**
     * Verify that the appender name is {@code null} by default,
     * can be set, and the same value is returned by {@code getName()}.
     */
    @Test
    public void testNameManagement() {
        NPEAppender<String> appender = new NPEAppender<>();

        // default name should be null
        assertNull("Appender name should be null before it is set", appender.getName());

        // set a name and verify it is stored correctly
        String expectedName = "myNPEAppender";
        appender.setName(expectedName);
        assertEquals("Appender name should match the value set via setName()", expectedName, appender.getName());
    }

    /**
     * Verify the life‑cycle contract: after {@code start()} the appender reports
     * {@code isStarted() == true}; after {@code stop()} it reports false.
     */
    @Test
    public void testLifeCycle() {
        NPEAppender<Integer> appender = new NPEAppender<>();

        // initially not started
        assertFalse("Appender should not be started before start() is called", appender.isStarted());

        // start the appender
        appender.start();
        assertTrue("Appender should be started after start() is called", appender.isStarted());

        // calling start() again must keep the started state
        appender.start();
        assertTrue("Appender should remain started after a second start()", appender.isStarted());

        // stop the appender
        appender.stop();
        assertFalse("Appender should not be started after stop() is called", appender.isStarted());

        // calling stop() again must keep the stopped state
        appender.stop();
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }

    /**
     * The {@code append} implementation of {@link NPEAppender} unconditionally
     * throws {@link NullPointerException}.  When the appender is started,
     * {@code doAppend} must delegate to {@code append} and therefore also throw
     * the exception.
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsNPEWhenStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();                 // make sure the appender is in started state
        appender.doAppend("anyEvent");    // should propagate NullPointerException
    }

    /**
     * When the appender has **not** been started, {@code doAppend} must not
     * invoke {@code append}.  The concrete {@code NPEAppender} throws an NPE
     * from {@code append}, therefore the call below must complete without an
     * exception.
     */
    @Test
    public void testDoAppendNoExceptionWhenNotStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        // Appender is deliberately left in the default (not started) state
        try {
            appender.doAppend("eventWithoutStart");
        } catch (Exception e) {
            fail("doAppend should not throw when the appender is not started, but got: " + e);
        }
    }

    /**
     * Verify that the filter‑related methods inherited from {@link AppenderBase}
     * behave as expected for a freshly created appender.
     */
    @Test
    public void testFilterManagement() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Initially there are no filters attached
        assertTrue("Filter list should be empty initially", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Adding a filter should make the list non‑empty
        Filter<String> dummyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                // For test purposes we simply return NEUTRAL
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(dummyFilter);
        assertThat("Filter list should contain the added filter",
                appender.getCopyOfAttachedFiltersList(),
                Matchers.hasItem(dummyFilter));

        // The decision for a sample event should be the filter's reply
        FilterReply decision = appender.getFilterChainDecision("sampleEvent");
        assertEquals("Filter chain decision should be NEUTRAL as returned by the dummy filter",
                FilterReply.NEUTRAL, decision);

        // Clearing filters should bring the list back to empty
        appender.clearAllFilters();
        assertTrue("Filter list should be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /**
     * Verify that {@code toString()} returns a non‑null representation that
     * contains the simple class name.  This is a lightweight sanity check for
     * the inherited implementation.
     */
    @Test
    public void testToStringContainsClassName() {
        NPEAppender<Integer> appender = new NPEAppender<>();
        String description = appender.toString();
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the class name", description, Matchers.containsString(NPEAppender.class.getSimpleName()));
    }
}
