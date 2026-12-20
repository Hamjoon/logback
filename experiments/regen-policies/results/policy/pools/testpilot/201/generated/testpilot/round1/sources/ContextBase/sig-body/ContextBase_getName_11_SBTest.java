package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getName_11_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Assert: the default name should be null
        assertNull("Default context name should be null", context.getName());

        // Act: set a specific name
        String expectedName = "myTestContext";
        context.setName(expectedName);

        // Assert: getName should return the name that was set
        assertEquals("Context name should match the value set via setName()", expectedName, context.getName());
    }
}
