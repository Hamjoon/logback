package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_SDTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Initially the name should be null
        assertNull("Initial name should be null", appender.getName());

        // Set a name and verify it is stored correctly
        String firstName = "TestAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to firstName", firstName, appender.getName());

        // Change the name and verify the update
        String secondName = "AnotherAppender";
        appender.setName(secondName);
        assertEquals("Name should be updated to secondName", secondName, appender.getName());

        // Setting the name to null should result in a null name
        appender.setName(null);
        assertNull("Name should be null after setting to null", appender.getName());
    }
}
