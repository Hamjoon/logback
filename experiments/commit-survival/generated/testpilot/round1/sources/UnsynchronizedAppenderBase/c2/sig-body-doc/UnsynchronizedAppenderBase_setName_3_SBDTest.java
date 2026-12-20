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
                // No-op for testing
            }
        };

        // Initially the name should be null
        assertNull("Appender name should be null before setName()", appender.getName());

        // Set a name and verify it is stored correctly
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Appender name should match the value set by setName()", firstName, appender.getName());

        // Change the name and verify the update
        String secondName = "anotherAppender";
        appender.setName(secondName);
        assertEquals("Appender name should reflect the most recent setName() call", secondName, appender.getName());
    }
}
