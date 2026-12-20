package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_SDTest {

    /**
     * Simple concrete implementation of {@link AppenderBase} so that we can
     * instantiate it and exercise {@code setName(String)}.
     */
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually log anything.
        }
    }

    @Test
    public void testSetName() {
        TestAppender appender = new TestAppender();

        // Initially the name should be null.
        assertNull("Name should be null before it is set", appender.getName());

        // Set a non‑null name and verify it is stored correctly.
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the value provided", firstName, appender.getName());

        // Change the name to another value and verify the update.
        String secondName = "anotherAppender";
        appender.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, appender.getName());

        // Setting the name to null should result in a null name.
        appender.setName(null);
        assertNull("Name should be null after setting it to null", appender.getName());
    }
}
