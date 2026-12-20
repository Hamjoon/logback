package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class AppenderBase_setName_3_SBTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before it is set", appender.getName());

        // Set a name and verify it is stored correctly
        String firstName = "TestAppender";
        appender.setName(firstName);
        assertEquals("Name should match the value set", firstName, appender.getName());

        // Change the name and verify the new value
        String secondName = "AnotherName";
        appender.setName(secondName);
        assertThat("Name should be updated to the new value", appender.getName(), Matchers.is(secondName));

        // Setting the name to null should clear it
        appender.setName(null);
        assertNull("Name should be null after being set to null", appender.getName());
    }
}
