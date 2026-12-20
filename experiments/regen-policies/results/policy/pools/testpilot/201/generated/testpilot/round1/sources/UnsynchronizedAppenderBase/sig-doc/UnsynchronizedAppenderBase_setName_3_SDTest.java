package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_SDTest {

    // Minimal concrete implementation of the abstract UnsynchronizedAppenderBase
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes
        }
    }

    @Test
    public void testSetName() {
        TestAppender appender = new TestAppender();

        // First assignment
        String firstName = "firstAppender";
        appender.setName(firstName);
        assertEquals("Appender name should be set to the first value", firstName, appender.getName());

        // Re‑assignment to a different value
        String secondName = "secondAppender";
        appender.setName(secondName);
        assertEquals("Appender name should be updated to the second value", secondName, appender.getName());

        // Setting to null should simply store null (no exception expected)
        appender.setName(null);
        assertNull("Appender name should be null after setting null", appender.getName());
    }
}
