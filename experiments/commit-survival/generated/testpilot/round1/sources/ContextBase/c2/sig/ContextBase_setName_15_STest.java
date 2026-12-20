package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_15_STest {

    @Test
    public void testSetName() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Initially the name should be null
        assertNull("Context name should be null before setting", context.getName());

        // Set the name for the first time – should succeed
        String firstName = "firstContext";
        context.setName(firstName);
        assertEquals("Context name should be set to the first value", firstName, context.getName());

        // Attempt to set the name a second time – should throw IllegalStateException
        try {
            context.setName("secondContext");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message contains an indication of the problem
            assertTrue("Exception message should mention that the name has already been set",
                    e.getMessage().toLowerCase().contains("already"));
        }

        // Ensure the name has not changed after the failed attempt
        assertEquals("Context name should remain unchanged after failed setName", firstName, context.getName());
    }
}
