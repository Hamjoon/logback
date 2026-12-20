package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class NOPAppenderTest {

    /**
     * Verify that the appender name can be set and retrieved correctly.
     */
    @Test
    public void testNameProperty() {
        NOPAppender<String> appender = new NOPAppender<>();
        // default name is null
        assertNull(appender.getName());

        appender.setName("myNOPAppender");
        assertEquals("myNOPAppender", appender.getName());
    }

    /**
     * Verify the LifeCycle contract: start() marks the appender as started,
     * stop() clears the started flag and the initial state is not started.
     */
    @Test
    public void testLifecycle() {
        NOPAppender<String> appender = new NOPAppender<>();

        // initially not started
        assertFalse(appender.isStarted());

        // after start it must be started
        appender.start();
        assertTrue(appender.isStarted());

        // after stop it must be not started again
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /**
     * The {@code doAppend} method should delegate to {@code append} without throwing
     * any exception, regardless of the event object (including {@code null}).
     * When the appender is started this delegation is allowed.
     */
    @Test
    public void testDoAppendWhenStarted() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();               // make it started

        // No exception must be thrown for a normal event
        appender.doAppend("some event");

        // No exception must be thrown for a null event
        appender.doAppend(null);
    }

    /**
     * When the appender has not been started, {@code doAppend} must *not* throw
     * an exception – Logback's {@code AppenderBase} silently discards the event.
     */
    @Test
    public void testDoAppendWhenNotStarted() {
        NOPAppender<String> appender = new NOPAppender<>();

        // Appender is not started; calling doAppend must be safe
        appender.doAppend("event that should be ignored");
        appender.doAppend(null);
    }

    /**
     * Verify that the filter list is initially empty and that clearing the filters
     * leaves it empty.  We do not add real filters because creating a concrete
     * {@code Filter} implementation would require subclassing an abstract class,
     * which is prohibited by the test‑generation rules.
     */
    @Test
    public void testFilterManagementInitiallyEmpty() {
        NOPAppender<String> appender = new NOPAppender<>();

        // The attached filters list should be empty right after construction
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // Clearing filters on an already‑empty list must keep it empty
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /**
     * The default filter‑chain decision for an appender that has no filters
     * should be {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDefaultFilterChainDecision() {
        NOPAppender<String> appender = new NOPAppender<>();

        FilterReply decision = appender.getFilterChainDecision("any event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    /**
     * {@code toString()} should never return {@code null} and must contain the class name.
     */
    @Test
    public void testToString() {
        NOPAppender<String> appender = new NOPAppender<>();
        String representation = appender.toString();

        assertNotNull(representation);
        assertTrue(representation.contains(NOPAppender.class.getSimpleName()));
    }
}
