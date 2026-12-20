package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link UnsynchronizedAppenderBase#setName(String)}.
 */
public class UnsynchronizedAppenderBase_setName_3_STest {

    /**
     * A minimal concrete implementation of {@link UnsynchronizedAppenderBase}
     * so that we can instantiate it.
     */
    private static class DummyAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the base class functionality for this test.
        }
    }

    @Test
    public void testSetName() {
        DummyAppender appender = new DummyAppender();

        // Initially the name should be null.
        assertNull("Name should be null before it is set", appender.getName());

        // Set a non‑null name and verify it is stored correctly.
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the value provided", firstName, appender.getName());

        // Overwrite the name with another non‑null value.
        String secondName = "anotherName";
        appender.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, appender.getName());

        // Finally set the name to null and verify that the getter reflects this.
        appender.setName(null);
        assertNull("Name should be null after being set to null", appender.getName());
    }
}
