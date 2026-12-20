package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_SBDTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before it is set", appender.getName());

        // Set a name and verify it is stored correctly
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should match the value set first", firstName, appender.getName());

        // Change the name and verify the new value is reflected
        String secondName = "newAppenderName";
        appender.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, appender.getName());
    }
}
