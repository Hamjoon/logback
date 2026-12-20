package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_SDTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No-op for testing
            }
        };

        // Initially the name should be null
        assertNull("Initial name should be null", appender.getName());

        // Set a name and verify it is stored correctly
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to firstName", firstName, appender.getName());

        // Change the name and verify the new value
        String secondName = "newAppender";
        appender.setName(secondName);
        assertEquals("Name should be updated to secondName", secondName, appender.getName());

        // Setting the name to null should result in a null name
        appender.setName(null);
        assertNull("Name should be null after setting null", appender.getName());
    }
}
