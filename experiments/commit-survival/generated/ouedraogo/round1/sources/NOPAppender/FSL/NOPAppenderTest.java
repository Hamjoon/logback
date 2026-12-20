package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class NOPAppenderTest {

    @Test
    public void testLifecycleStartStop() {
        NOPAppender<String> appender = new NOPAppender<>();

        // initially not started
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // start once
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // start again – should stay started and not throw
        appender.start();
        assertTrue("Appender should remain started after second start()", appender.isStarted());

        // stop
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // stop again – should stay stopped and not throw
        appender.stop();
        assertFalse("Appender should remain stopped after second stop()", appender.isStarted());
    }

    @Test
    public void testNameProperty() {
        NOPAppender<Integer> appender = new NOPAppender<>();

        // default name is null
        assertNull("Default name should be null", appender.getName());

        // set a name and retrieve it
        String testName = "my-nop-appender";
        appender.setName(testName);
        assertEquals("Name getter should return the value set via setName()", testName, appender.getName());

        // change the name
        String newName = "another-name";
        appender.setName(newName);
        assertEquals("Name should be updated when setName() is called again", newName, appender.getName());
    }

    @Test
    public void testDoAppendDoesNotThrowWhenStarted() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();
        assertTrue(appender.isStarted());

        // Append a normal event – should not throw and do nothing
        try {
            appender.doAppend("some-event");
        } catch (Exception e) {
            fail("doAppend should not throw an exception for a normal event: " + e);
        }

        // Append a null event – should also not throw
        try {
            appender.doAppend(null);
        } catch (Exception e) {
            fail("doAppend should not throw an exception for a null event: " + e);
        }
    }

    @Test
    public void testDoAppendIsIgnoredWhenStopped() {
        NOPAppender<String> appender = new NOPAppender<>();
        // Appender is not started; calling doAppend should be ignored (no exception)
        try {
            appender.doAppend("event-while-stopped");
        } catch (Exception e) {
            fail("doAppend should not throw when the appender is not started: " + e);
        }
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        NOPAppender<Object> appender = new NOPAppender<>();
        String description = appender.toString();
        assertNotNull("toString() should never return null", description);
        assertThat("toString() should contain the simple class name",
                description, org.hamcrest.Matchers.containsString("NOPAppender"));
    }

    @Test
    public void testAppenderImplementsExpectedInterfaces() {
        NOPAppender<Integer> appender = new NOPAppender<>();

        // Verify that the appender is an instance of the LifeCycle interface
        assertTrue("NOPAppender should implement LifeCycle", appender instanceof LifeCycle);

        // Verify that the appender is an instance of AppenderBase (indirectly through inheritance)
        assertTrue("NOPAppender should extend AppenderBase", appender instanceof AppenderBase);
    }
}
