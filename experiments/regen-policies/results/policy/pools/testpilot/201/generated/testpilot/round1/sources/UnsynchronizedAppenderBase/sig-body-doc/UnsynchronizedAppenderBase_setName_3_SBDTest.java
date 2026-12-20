package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_SBDTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Initial name should be null
        assertNull(appender.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "firstAppender";
        appender.setName(firstName);
        assertEquals(firstName, appender.getName());

        // Change the name and verify the new value is reflected
        String secondName = "secondAppender";
        appender.setName(secondName);
        assertEquals(secondName, appender.getName());

        // Setting the name to null should result in a null name
        appender.setName(null);
        assertNull(appender.getName());
    }
}
