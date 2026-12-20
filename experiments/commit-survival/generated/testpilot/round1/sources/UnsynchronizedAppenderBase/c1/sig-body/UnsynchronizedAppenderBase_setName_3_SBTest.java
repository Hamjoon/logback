package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link UnsynchronizedAppenderBase#setName(String)}.
 */
public class UnsynchronizedAppenderBase_setName_3_SBTest {

    /**
     * Simple concrete appender used for testing the {@code setName} method.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing
        }
    }

    @Test
    public void testSetName() {
        TestAppender appender = new TestAppender();

        // Verify default name is null
        assertNull("Initial name should be null", appender.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the provided value", firstName, appender.getName());

        // Change the name to another value and verify the update
        String secondName = "anotherName";
        appender.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, appender.getName());

        // Set the name to null and verify it becomes null again
        appender.setName(null);
        assertNull("Name should be null after setting to null", appender.getName());
    }
}
