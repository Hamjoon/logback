package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the {@code stop()} method of {@link StringListAppender}.
 * <p>
 * The original test relied on Logback‑classic's {@code ILoggingEvent} which is not
 * available in the current classpath.  This version accesses the internal
 * {@code List<String>} used by {@code StringListAppender} via reflection, adds a
 * dummy formatted message, and then verifies that {@code stop()} clears the list
 * and marks the appender as stopped.
 * </p>
 */
public class StringListAppender_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Create the appender under test
        StringListAppender appender = new StringListAppender();

        // The appender must be started before it can accept events
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // --------------------------------------------------------------------
        // Access the internal list that stores formatted messages.
        // The field is called either "stringList" (in newer Logback versions) or
        // simply "list" (in older versions).  We try both names.
        // --------------------------------------------------------------------
        Field listField;
        try {
            listField = StringListAppender.class.getDeclaredField("stringList");
        } catch (NoSuchFieldException e) {
            listField = StringListAppender.class.getDeclaredField("list");
        }
        listField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<String> stringList = (List<String>) listField.get(appender);

        // Simulate an appended formatted message (normally done via doAppend)
        stringList.add("formatted-message");

        // Verify that the message is present
        assertEquals("Appender should contain exactly one formatted message", 1, stringList.size());
        assertEquals("formatted-message", stringList.get(0));

        // Invoke stop()
        appender.stop();

        // After stop, the internal list must be cleared and the appender must be stopped
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        assertTrue("String list should be cleared after stop()", stringList.isEmpty());
    }
}
