package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_SBDTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Verify initial name is null
        assertNull("Initial name should be null", appender.getName());

        // Set a new name and verify it is stored correctly
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        assertEquals("Appender name should be set to the provided value", expectedName, appender.getName());

        // Change the name again to ensure the setter overwrites the previous value
        String newName = "anotherName";
        appender.setName(newName);
        assertEquals("Appender name should be updated to the new value", newName, appender.getName());

        // Setting the name to null should result in a null name (no validation in setName)
        appender.setName(null);
        assertNull("Appender name should be null after setting null", appender.getName());
    }
}
