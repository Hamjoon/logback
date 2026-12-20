package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_STest {

    @Test
    public void testSetName() {
        // Create a concrete AppenderBase instance (the class is abstract)
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Initially the name should be null
        assertNull("Initial name must be null", appender.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to firstName", firstName, appender.getName());

        // Change the name and verify the new value is reflected
        String secondName = "newName";
        appender.setName(secondName);
        assertEquals("Name should be updated to secondName", secondName, appender.getName());

        // Setting the name to null should result in a null name without throwing
        appender.setName(null);
        assertNull("Name should be null after setting null", appender.getName());
    }
}
