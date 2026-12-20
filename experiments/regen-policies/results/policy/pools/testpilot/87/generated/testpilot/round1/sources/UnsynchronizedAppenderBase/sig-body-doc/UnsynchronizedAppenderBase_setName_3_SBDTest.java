package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_SBDTest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Initially the name should be null
        assertNull("Initial name should be null", appender.getName());

        // Set a regular name and verify
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the provided value", firstName, appender.getName());

        // Change the name to another value (including empty string) and verify again
        String secondName = "";
        appender.setName(secondName);
        assertEquals("Name should be updated to the new value (empty string)", secondName, appender.getName());

        // Finally set the name to null and verify that the getter reflects it
        appender.setName(null);
        assertNull("Name should be null after setting null", appender.getName());
    }
}
