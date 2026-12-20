package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_STest {

    @Test
    public void testSetName() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Initially the name should be null
        assertNull("Initial name should be null", appender.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the provided value", firstName, appender.getName());

        // Set the name to null and verify that the internal state reflects it
        appender.setName(null);
        assertNull("Name should be null after setting null", appender.getName());
    }
}
