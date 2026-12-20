package ch.qos.logback.core.helpers;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;


import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class NOPAppenderTest {

    /**
     * Verify that the NOPAppender can be instantiated and that its
     * {@code doAppend} method does not throw any exception when called
     * with a normal event object.
     */
    @Test
    public void testDoAppendWithValidEvent() {
        NOPAppender<String> appender = new NOPAppender<>();
        // The appender does not need to be started – the base class permits
        // appending regardless of lifecycle state.
        appender.doAppend("test event");
        // No state to verify – the test passes if no exception is thrown.
    }

    /**
     * Verify that {@code doAppend} also tolerates a {@code null} event
     * without throwing a {@link NullPointerException}.
     */
    @Test
    public void testDoAppendWithNullEvent() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.doAppend(null); // should be a no‑op
    }

    /**
     * Verify lifecycle behaviour: after {@code start()} the appender reports
     * {@code isStarted()} as {@code true}; after {@code stop()} it reports
     * {@code false}. Re‑starting and re‑stopping must keep the contract.
     */
    @Test
    public void testLifecycleStartStop() {
        NOPAppender<String> appender = new NOPAppender<>();

        // Initially not started
        assertFalse(appender.isStarted());

        // Start once
        appender.start();
        assertTrue(appender.isStarted());

        // Starting again must keep it started
        appender.start();
        assertTrue(appender.isStarted());

        // Stop once
        appender.stop();
        assertFalse(appender.isStarted());

        // Stopping again must keep it stopped
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /**
     * Verify that the name can be set and retrieved correctly, including
     * edge cases such as {@code null} and empty strings.
     */
    @Test
    public void testSetNameAndGetName() {
        NOPAppender<String> appender = new NOPAppender<>();

        // Normal name
        String normalName = "MyAppender";
        appender.setName(normalName);
        assertEquals(normalName, appender.getName());

        // Empty string name
        appender.setName("");
        assertEquals("", appender.getName());

        // Null name
        appender.setName(null);
        assertNull(appender.getName());
    }

    /**
     * Verify that {@code toString()} never returns {@code null} and contains
     * the class name – a minimal sanity check.
     */
    @Test
    public void testToStringNotNull() {
        NOPAppender<String> appender = new NOPAppender<>();
        String s = appender.toString();
        assertNotNull(s);
        assertTrue(s.contains(NOPAppender.class.getSimpleName()));
    }

    /**
     * Verify that filter‑related methods do not throw when used with a
     * simple custom filter implementation. The concrete behaviour of the
     * filter chain is not exercised here – we only need to ensure that the
     * API can be called without error.
     */
    @Test
    public void testFilterMethods() {
        NOPAppender<String> appender = new NOPAppender<>();

        // Simple filter implementation that always returns NEUTRAL.
        Filter<String> alwaysNeutralFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        // Adding a filter should not throw
        appender.addFilter(alwaysNeutralFilter);
        // The list should contain exactly one filter
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size());

        // Clear all filters should leave the list empty
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // The filter chain decision for any event should be NEUTRAL (the default)
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("any event"));
    }
}
