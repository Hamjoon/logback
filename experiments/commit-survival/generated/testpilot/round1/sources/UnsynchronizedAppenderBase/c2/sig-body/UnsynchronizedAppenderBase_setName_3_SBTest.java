package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_SBTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Verify the default name is null
        assertNull(appender.getName());

        // Set a new name and verify it is stored correctly
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName());

        // Change the name again to ensure the setter updates the field
        String anotherName = "anotherName";
        appender.setName(anotherName);
        assertEquals(anotherName, appender.getName());
    }
}
