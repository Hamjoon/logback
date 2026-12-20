package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_STest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: set the name for the first time
        String firstName = "myContext";
        context.setName(firstName);

        // Assert: the name is stored correctly
        assertEquals("The context name should be set to the first value provided.", firstName, context.getName());

        // Act & Assert: attempting to set the name a second time should throw IllegalStateException
        try {
            context.setName("anotherName");
            fail("Expected IllegalStateException when setting the context name a second time.");
        } catch (IllegalStateException e) {
            // Expected exception – optionally verify the message
            assertTrue("Exception message should mention that the name has already been set.",
                    e.getMessage().toLowerCase().contains("already"));
        }
    }
}
