package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_getName_1_STest {

    @Test
    public void testGetName() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before it is set", appender.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myAppender";
        appender.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, appender.getName());
    }
}
