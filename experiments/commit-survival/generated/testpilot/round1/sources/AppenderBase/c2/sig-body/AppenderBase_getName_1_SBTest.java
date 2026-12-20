package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Create a concrete instance of the abstract AppenderBase via an anonymous subclass
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // By default the name should be null
        assertNull("Appender name should be null before it is set", appender.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "MyTestAppender";
        appender.setName(expectedName);
        assertEquals("Appender name should match the value set via setName()", expectedName, appender.getName());
    }
}
