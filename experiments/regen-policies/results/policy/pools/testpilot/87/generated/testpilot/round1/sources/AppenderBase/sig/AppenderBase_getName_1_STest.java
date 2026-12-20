package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_getName_1_STest {

    @Test
    public void testGetName() {
        // Create a minimal concrete AppenderBase instance (AppenderBase is abstract)
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no-op for testing
            }
        };

        // By default the name should be null
        assertNull("Appender name should be null before it is set", appender.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        assertEquals("Appender name should match the value set via setName()", expectedName, appender.getName());

        // Change the name again to ensure the getter reflects updates
        String newName = "anotherName";
        appender.setName(newName);
        assertEquals("Appender name should reflect the most recent setName() call", newName, appender.getName());
    }
}
