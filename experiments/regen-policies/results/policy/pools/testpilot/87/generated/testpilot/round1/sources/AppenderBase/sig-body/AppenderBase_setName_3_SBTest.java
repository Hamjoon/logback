package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_SBTest {

    // Minimal concrete implementation of the abstract AppenderBase
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no-op for testing
        }
    }

    @Test
    public void testSetName() {
        TestAppender appender = new TestAppender();

        // Initially the name should be null
        assertNull("Initial name should be null", appender.getName());

        // Set a non‑null name and verify
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the provided value", firstName, appender.getName());

        // Set the name to null and verify that the field is cleared
        appender.setName(null);
        assertNull("Name should be null after setting to null", appender.getName());
    }
}
