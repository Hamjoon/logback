package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_STest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Verify initial name is null
        assertNull("Initial name should be null", appender.getName());

        // Set a new name
        String expectedName = "myTestAppender";
        appender.setName(expectedName);

        // Verify that the name was correctly stored
        assertEquals("Appender name should be updated by setName", expectedName, appender.getName());

        // Change the name again to ensure mutability
        String secondName = "secondName";
        appender.setName(secondName);
        assertEquals("Appender name should reflect the latest setName call", secondName, appender.getName());
    }
}
