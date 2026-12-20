package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_STest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract AppenderBase
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Initially the name should be null
        assertNull(appender.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "TestAppender";
        appender.setName(firstName);
        assertEquals(firstName, appender.getName());

        // Change the name to a different value
        String secondName = "AnotherName";
        appender.setName(secondName);
        assertEquals(secondName, appender.getName());

        // Setting the name to null should result in a null name
        appender.setName(null);
        assertNull(appender.getName());
    }
}
