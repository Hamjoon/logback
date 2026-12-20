package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_SBTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no-op
            }
        };

        // Initial name assignment
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set to the first value", firstName, appender.getName());

        // Re‑assign a different name
        String secondName = "newAppender";
        appender.setName(secondName);
        assertEquals("Name should be updated to the second value", secondName, appender.getName());

        // Assign null (allowed by the implementation)
        appender.setName(null);
        assertNull("Name should be null after setting null", appender.getName());
    }
}
