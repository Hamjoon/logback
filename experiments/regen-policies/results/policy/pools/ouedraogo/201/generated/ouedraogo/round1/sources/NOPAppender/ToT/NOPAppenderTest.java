package ch.qos.logback.core.helpers;
import ch.qos.logback.core.filter.Filter;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class NOPAppenderTest {

    /**
     * Verify that the default name of a newly created NOPAppender is {@code null}
     * and that the {@code setName}/{@code getName} contract works as expected.
     */
    @Test
    public void testNameGetterSetter() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertNull("New appender should have no name", appender.getName());

        String testName = "myNOP";
        appender.setName(testName);
        assertEquals("Name should be set correctly", testName, appender.getName());
    }

    /**
     * Verify the LifeCycle behaviour: before {@code start()} the appender is not started,
     * after {@code start()} it reports {@code true}, and after {@code stop()} it reports {@code false}.
     */
    @Test
    public void testLifecycleStartStop() {
        NOPAppender<String> appender = new NOPAppender<>();

        // initially not started
        assertFalse("Appender must not be started before start()", appender.isStarted());

        appender.start();
        assertTrue("Appender must be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender must not be started after stop()", appender.isStarted());
    }

    /**
     * Ensure that {@code doAppend} can be called with a non‑null event after the appender
     * has been started and that it does not throw any exception (the method body is a no‑op).
     */
    @Test
    public void testDoAppendWhenStarted() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();

        // Should not throw any exception
        appender.doAppend("test-event");
        // No observable side‑effects, the test passes if no exception is raised
    }

    /**
     * Ensure that {@code doAppend} can be called before the appender is started.
     * According to {@link AppenderBase#doAppend(Object)} the call should be ignored
     * (or at worst logged) but must never throw.
     */
    @Test
    public void testDoAppendWhenNotStarted() {
        NOPAppender<String> appender = new NOPAppender<>();

        // No start() call – should be safe
        appender.doAppend("event-before-start");
        // No exception means the test passes
    }

    /**
     * Verify that {@code doAppend} tolerates a {@code null} event object.
     */
    @Test
    public void testDoAppendWithNullEvent() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();

        // Null event should be safely ignored
        appender.doAppend(null);
    }

    /**
     * The {@code toString()} implementation of {@link AppenderBase} should never return {@code null}.
     * This test simply checks the contract.
     */
    @Test
    public void testToStringNotNull() {
        NOPAppender<String> appender = new NOPAppender<>();
        String description = appender.toString();
        assertNotNull("toString() must not return null", description);
        // The description normally contains the class name; a minimal sanity check:
        assertTrue("toString() should contain class name",
                description.contains(NOPAppender.class.getSimpleName()));
    }

    /**
     * Verify that the filter chain handling does not interfere with the no‑op behaviour.
     * Adding a filter that always returns {@link FilterReply#DENY} should still result
     * in no exception when {@code doAppend} is invoked. The filter itself is a concrete
     * class from the library, but we only need its existence – we do not depend on its
     * internal logic.
     */
    @Test
    public void testAddFilterDoesNotBreakDoAppend() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();

        // Use an anonymous Filter that denies everything
        Filter<String> denyAllFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(denyAllFilter);

        // Even though the filter denies, the call must not throw
        appender.doAppend("any-event");
    }
}
