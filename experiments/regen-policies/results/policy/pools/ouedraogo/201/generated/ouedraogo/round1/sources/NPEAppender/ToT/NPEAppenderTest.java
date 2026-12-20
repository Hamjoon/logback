package ch.qos.logback.core.testUtil;
import ch.qos.logback.core.filter.Filter;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class NPEAppenderTest {

    /**
     * Verify that the name can be set and retrieved correctly.
     */
    @Test
    public void testNameGetterSetter() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNull("Initial name should be null", appender.getName());

        String name = "myNPEAppender";
        appender.setName(name);
        assertEquals("Name should be the one that was set", name, appender.getName());
    }

    /**
     * Verify the life‑cycle methods. After {@code start()} the appender reports
     * {@code isStarted()==true}, after {@code stop()} it reports {@code false}.
     */
    @Test
    public void testStartStopIsStarted() {
        NPEAppender<Integer> appender = new NPEAppender<>();

        assertFalse("Appender should not be started initially", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    /**
     * When the appender is started, {@code doAppend()} must delegate to the
     * overridden {@code append()} method which always throws {@link NullPointerException}.
     * The test confirms that the exception propagates.
     */
    @Test
    public void testDoAppendThrowsNPEAfterStart() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();

        try {
            appender.doAppend("any event");
            fail("Expected NullPointerException to be thrown by append()");
        } catch (NullPointerException e) {
            // expected – the overridden append() always throws this exception
        }
    }

    /**
     * Before the appender is started, {@code doAppend()} must *not* invoke
     * {@code append()}. The concrete implementation in {@link AppenderBase}
     * simply returns without delegating to {@code append()} when the appender
     * is not started. Therefore no {@link NullPointerException} should be seen.
     */
    @Test
    public void testDoAppendDoesNotThrowBeforeStart() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Appender has not been started yet
        try {
            appender.doAppend("any event");
            // No exception expected – the call should be ignored by AppenderBase
        } catch (Exception e) {
            fail("No exception should be thrown when doAppend is called before start(): " + e);
        }
    }

    /**
     * The filter list inherited from {@link AppenderBase} should be empty
     * immediately after construction.
     */
    @Test
    public void testInitialFilterListIsEmpty() {
        NPEAppender<Object> appender = new NPEAppender<>();
        List<Filter<Object>> filters = appender.getCopyOfAttachedFiltersList();
        assertNotNull("Filter list should never be null", filters);
        assertTrue("Filter list should be empty initially", filters.isEmpty());
    }

    /**
     * The default filter chain decision for an event when no filters are attached
     * should be {@link FilterReply#NEUTRAL}. This is the behaviour defined in
     * {@link AppenderBase#getFilterChainDecision(Object)}.
     */
    @Test
    public void testDefaultFilterChainDecision() {
        NPEAppender<String> appender = new NPEAppender<>();
        // No filters attached – the decision must be NEUTRAL
        FilterReply decision = appender.getFilterChainDecision("some event");
        assertEquals("Default filter chain decision should be NEUTRAL",
                FilterReply.NEUTRAL, decision);
    }

    /**
     * Verify that {@code toString()} returns a non‑null string that contains the
     * appender's name (if a name has been set). This is a simple sanity check for
     * the inherited implementation.
     */
    @Test
    public void testToStringContainsName() {
        NPEAppender<Integer> appender = new NPEAppender<>();
        String defaultString = appender.toString();
        assertNotNull("toString() must not return null", defaultString);

        String name = "testAppender";
        appender.setName(name);
        String withName = appender.toString();
        assertTrue("toString() should contain the appender name after it is set",
                withName.contains(name));
    }
}
