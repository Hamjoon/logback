package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getName_11_STest {

    @Test
    public void testGetName() {
        // Create a new ContextBase instance
        ContextBase context = new ContextBase();

        // By default the name should be null
        assertNull("Default context name should be null", context.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestContext";
        context.setName(expectedName);
        assertEquals("Context name should match the value set via setName()", expectedName, context.getName());
    }
}
