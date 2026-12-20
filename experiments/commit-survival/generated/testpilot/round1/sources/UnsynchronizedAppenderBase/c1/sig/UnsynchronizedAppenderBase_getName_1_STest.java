package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_getName_1_STest {

    @Test
    public void testGetName() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // By default the name should be null
        assertNull("Default name should be null", appender.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myAppender";
        appender.setName(expectedName);
        assertEquals("Name should match the value set via setName()", expectedName, appender.getName());

        // Change the name again to ensure the getter reflects updates
        String newName = "anotherAppender";
        appender.setName(newName);
        assertEquals("Name should reflect the most recent setName() call", newName, appender.getName());
    }
}
