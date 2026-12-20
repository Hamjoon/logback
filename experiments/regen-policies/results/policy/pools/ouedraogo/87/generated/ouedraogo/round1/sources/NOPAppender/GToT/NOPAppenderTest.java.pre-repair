package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery (methods inherited from {@link AppenderBase}).</li>
 *   <li>Normal usage (starting, stopping, naming, appending).</li>
 *   <li>Edge‑case scenarios (null events, invoking {@code doAppend} before start/after stop,
 *       repeated lifecycle calls).</li>
 *   <li>Verification that no unexpected exceptions are thrown (the appender is a no‑op).</li>
 * </ul>
 *
 * The generic type of the appender is {@link String} – any concrete type works because the
 * implementation never inspects the event object.
 */
public class NOPAppenderTest {

    /**
     * Helper that creates a fresh, not‑started NOPAppender.
     */
    private NOPAppender<String> createAppender() {
        return new NOPAppender<>();
    }

    /* --------------------------------------------------------------------- *
     *  1.  Basic lifecycle tests
     * --------------------------------------------------------------------- */

    @Test
    public void testStartStopLifecycle() {
        NOPAppender<String> appender = createAppender();

        // initially stopped
        assertFalse("Appender should not be started initially", appender.isStarted());

        // start once
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // start again – should stay started and not throw
        appender.start();
        assertTrue("Appender should remain started after a second start()", appender.isStarted());

        // stop once
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // stop again – should stay stopped and not throw
        appender.stop();
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  2.  Name handling
     * --------------------------------------------------------------------- */

    @Test
    public void testSetNameAndGetName() {
        NOPAppender<String> appender = createAppender();

        // default name is null
        assertNull("Default name should be null", appender.getName());

        // set a regular name
        String name = "myNOPAppender";
        appender.setName(name);
        assertEquals("Getter should return the name that was set", name, appender.getName());

        // change to another name
        String newName = "anotherName";
        appender.setName(newName);
        assertEquals("Getter should reflect the new name", newName, appender.getName());

        // set to null (allowed by the API)
        appender.setName(null);
        assertNull("Name can be set back to null", appender.getName());
    }

    /* --------------------------------------------------------------------- *
     *  3.  toString representation
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringContainsClassNameAndOptionalName() {
        NOPAppender<String> appender = createAppender();

        // without a name
        String withoutName = appender.toString();
        assertTrue("toString() should contain class name when no name is set",
                withoutName.contains(NOPAppender.class.getSimpleName()));

        // with a name
        String name = "myAppender";
        appender.setName(name);
        String withName = appender.toString();
        assertTrue("toString() should contain the configured name",
                withName.contains(name));
    }

    /* --------------------------------------------------------------------- *
     *  4.  Normal append operation (no‑op)
     * --------------------------------------------------------------------- */

    @Test
    public void testAppendDoesNothingWhenStarted() {
        NOPAppender<String> appender = createAppender();
        appender.start();                      // required for normal operation
        assertTrue(appender.isStarted());

        // The event object can be any instance; we use a simple String.
        String event = "testEvent";

        // The call must not throw and must not change any observable state.
        // Since NOPAppender does nothing, we simply ensure the call returns.
        appender.doAppend(event);
    }

    /* --------------------------------------------------------------------- *
     *  5.  Edge cases for doAppend
     * --------------------------------------------------------------------- */

    @Test
    public void testDoAppendWhenNotStarted() {
        NOPAppender<String> appender = createAppender();

        // Appender is not started – the base class is expected to drop the event
        // without throwing an exception.
        String event = "eventWhenStopped";
        appender.doAppend(event);
    }

    @Test
    public void testDoAppendAfterStop() {
        NOPAppender<String> appender = createAppender();
        appender.start();
        assertTrue(appender.isStarted());

        // Stop the appender
        appender.stop();
        assertFalse(appender.isStarted());

        // Append after stop – should be safely ignored.
        String event = "eventAfterStop";
        appender.doAppend(event);
    }

    @Test
    public void testDoAppendWithNullEvent() {
        NOPAppender<String> appender = createAppender();
        appender.start();   // start to go through the normal path

        // Null event should be accepted (AppenderBase checks for null before delegating)
        // and must not result in a NullPointerException.
        appender.doAppend(null);
    }

    /* --------------------------------------------------------------------- *
     *  6.  Filter related methods – basic sanity (no custom Filter needed)
     * --------------------------------------------------------------------- */

    @Test
    public void testFilterChainMethodsReturnDefaults() {
        NOPAppender<String> appender = createAppender();

        // By default there are no filters attached
        assertTrue("Filter list should be empty initially",
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // The default filter decision for a NOPAppender is NEUTRAL (as defined in AppenderBase)
        // We can verify that the method returns a non‑null value of type FilterReply.
        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertNotNull("Filter chain decision should never be null", decision);
    }
}
