package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_toString_23_SBTest {

    @Test
    public void testToString() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // By default the name is not set, so toString() should return null
        assertNull("Expected default toString() to be null when name is not set", context.toString());

        // Set a specific name and verify that toString() returns it
        String expectedName = "myTestContext";
        context.setName(expectedName);
        assertEquals("toString() should return the context name that was set", expectedName, context.toString());
    }
}
