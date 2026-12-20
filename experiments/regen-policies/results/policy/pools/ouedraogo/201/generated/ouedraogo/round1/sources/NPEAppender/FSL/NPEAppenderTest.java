package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;

import static org.junit.Assert.*;

public class NPEAppenderTest {

    /**
     * Verify that a newly created appender is not started.
     */
    @Test
    public void testInitialStateIsNotStarted() {
        NPEAppender<Object> appender = new NPEAppender<>();
        assertFalse("Appender should not be started before start() is called", appender.isStarted());
    }

    /**
     * Verify start()/stop() lifecycle handling.
     */
    @Test
    public void testStartAndStopLifecycle() {
        NPEAppender<Object> appender = new NPEAppender<>();

        // start the appender
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // stop the appender
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    /**
     * Verify that the name property can be set and retrieved.
     */
    @Test
    public void testNameGetterSetter() {
        NPEAppender<Object> appender = new NPEAppender<>();
        String testName = "my-npe-appender";

        // default name is null
        assertNull("Default name should be null", appender.getName());

        // set a name and verify
        appender.setName(testName);
        assertEquals("Name getter should return the value set via setName()", testName, appender.getName());
    }

    /**
     * The core contract of NPEAppender is that its {@code append} method always throws
     * a {@link NullPointerException}. The public {@code doAppend} method delegates to
     * {@code append}, therefore it must also throw the same exception for any non‑null
     * event object.
     */
    @Test
    public void testDoAppendAlwaysThrowsNullPointerException() {
        NPEAppender<String> appender = new NPEAppender<>();

        // The appender can be started – this does not change the behaviour of append().
        appender.start();

        // Use a representative event object.
        String event = "test-event";

        try {
            appender.doAppend(event);
            fail("Expected NullPointerException to be thrown by doAppend()");
        } catch (NullPointerException npe) {
            // Expected path – verify the message is null (the implementation throws a naked NPE)
            assertNull("Exception message should be null", npe.getMessage());
        }
    }

    /**
     * Ensure that even when the appender is not started, {@code doAppend} still throws the
     * NullPointerException defined by the implementation.
     */
    @Test
    public void testDoAppendWhenNotStarted() {
        NPEAppender<Integer> appender = new NPEAppender<>();

        // Do not start the appender.
        assertFalse(appender.isStarted());

        try {
            appender.doAppend(123);
            fail("Expected NullPointerException even when appender is not started");
        } catch (NullPointerException npe) {
            // Expected – nothing else to assert.
        }
    }

    /**
     * Verify that calling {@code doAppend} with a null event still results in a
     * {@link NullPointerException}. This matches the behaviour of the overridden
     * {@code append} method which does not guard against a null argument.
     */
    @Test
    public void testDoAppendWithNullEvent() {
        NPEAppender<Object> appender = new NPEAppender<>();
        appender.start();

        try {
            appender.doAppend(null);
            fail("Expected NullPointerException when event is null");
        } catch (NullPointerException npe) {
            // Expected.
        }
    }

    /**
     * Verify that the {@code toString()} implementation inherited from {@link AppenderBase}
     * does not throw and returns a non‑null string that contains the class name.
     */
    @Test
    public void testToStringDoesNotThrow() {
        NPEAppender<Object> appender = new NPEAppender<>();
        String description = appender.toString();
        assertNotNull("toString() should never return null", description);
        assertTrue("toString() should contain the simple class name",
                description.contains(NPEAppender.class.getSimpleName()));
    }
}
