package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Create a minimal concrete AppenderBase instance via an anonymous subclass
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // 1. Verify the default name is null before any explicit setting
        assertNull("Appender name should be null before being set", appender.getName());

        // 2. Set a name and verify that getName() returns the same value
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        assertEquals("Appender name should match the value set via setName()", expectedName, appender.getName());
    }
}
