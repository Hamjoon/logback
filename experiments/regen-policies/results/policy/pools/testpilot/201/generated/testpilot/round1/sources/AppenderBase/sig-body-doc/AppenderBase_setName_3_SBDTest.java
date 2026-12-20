package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_SBDTest {

    /**
     * Verify that {@link AppenderBase#setName(String)} correctly stores the supplied name
     * and that {@link AppenderBase#getName()} returns the same value.
     * The test also checks that the method accepts {@code null} without throwing.
     */
    @Test
    public void testSetName() {
        // Create a minimal concrete AppenderBase implementation for testing.
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for test
            }
        };

        // Initial name should be null.
        assertNull("Initial name must be null", appender.getName());

        // Set a non‑null name and verify.
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the value passed to setName", firstName, appender.getName());

        // Change the name and verify the update.
        String secondName = "anotherAppender";
        appender.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, appender.getName());

        // Set name to null and verify that it is accepted.
        appender.setName(null);
        assertNull("Name should be null after setting null", appender.getName());
    }
}
