package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_SDTest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Initially the name should be null
        assertNull("Initial name should be null", appender.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the provided value", firstName, appender.getName());

        // Set the name to null and verify that the getter reflects the change
        appender.setName(null);
        assertNull("Name should be null after setting null", appender.getName());
    }
}
