package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class NPEAppenderTest {

    /**
     * Verify that the name property can be set and retrieved correctly.
     */
    @Test
    public void testNameGetterSetter() {
        NPEAppender<Object> appender = new NPEAppender<>();
        assertNull("Initial name should be null", appender.getName());

        String testName = "myNPEAppender";
        appender.setName(testName);
        assertEquals("Name should be the one that was set", testName, appender.getName());
    }

    /**
     * Verify the life‑cycle methods start() and stop().
     * After start() the appender must report that it is started,
     * and after stop() it must report that it is not started.
     */
    @Test
    public void testLifecycleStartStop() {
        NPEAppender<Object> appender = new NPEAppender<>();

        // initially not started
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // start and verify
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // stop and verify
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    /**
     * The core contract of NPEAppender is that every call to {@code doAppend}
     * results in a NullPointerException, regardless of the event object or
     * the started state.
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsNPE_WithNonNullEvent() {
        NPEAppender<String> appender = new NPEAppender<>();
        // The appender does not need to be started for the exception to be thrown,
        // but we start it to cover the started‑state path as well.
        appender.start();
        appender.doAppend("any event");
    }

    /**
     * Verify that a null event also triggers the expected NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsNPE_WithNullEvent() {
        NPEAppender<Object> appender = new NPEAppender<>();
        appender.start();
        appender.doAppend(null);
    }

    /**
     * Ensure that multiple invocations of {@code doAppend} consistently throw
     * NullPointerException. This also demonstrates that the appender does not
     * retain any internal state that would suppress the exception after the
     * first call.
     */
    @Test
    public void testMultipleDoAppendCallsAllThrowNPE() {
        NPEAppender<Integer> appender = new NPEAppender<>();
        appender.start();

        for (int i = 0; i < 3; i++) {
            try {
                appender.doAppend(i);
                fail("Expected NullPointerException on iteration " + i);
            } catch (NullPointerException e) {
                // expected – continue with next iteration
            }
        }
    }

    /**
     * Verify that {@code toString()} does not return {@code null} and contains
     * the class name. This is a simple sanity check for the inherited implementation.
     */
    @Test
    public void testToStringNotNullAndContainsClassName() {
        NPEAppender<Object> appender = new NPEAppender<>();
        String description = appender.toString();
        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain the simple class name",
                description.contains(NPEAppender.class.getSimpleName()));
    }
}
