package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_toString_7_SBTest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Set a name for the appender
        String expectedName = "myTestAppender";
        appender.setName(expectedName);

        // Build the expected string representation using the actual runtime class name
        String expected = appender.getClass().getName() + "[" + expectedName + "]";

        // Verify that toString() returns the expected value
        assertEquals(expected, appender.toString());
    }
}
