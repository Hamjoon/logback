package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_STest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Pre‑condition: name should be null before any call to setName
        assertNull("Context name should be null initially", context.getName());

        // Act: set the name for the first time
        String firstName = "myContext";
        context.setName(firstName);

        // Assert: the name is stored correctly
        assertEquals("Context name should be set to the provided value", firstName, context.getName());

        // Act & Assert: attempting to set the name a second time must throw IllegalStateException
        try {
            context.setName("anotherName");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException e) {
            // Expected exception – verify the actual message used by ContextBase
            assertEquals("Context has been already given a name", e.getMessage());
        }
    }
}
