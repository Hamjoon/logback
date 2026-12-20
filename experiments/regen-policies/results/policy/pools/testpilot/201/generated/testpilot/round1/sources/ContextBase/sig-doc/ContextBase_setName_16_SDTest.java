package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_SDTest {

    @Test
    public void testSetName() {
        // Create a fresh ContextBase – its name should be the default one.
        ContextBase context = new ContextBase();
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());

        // Setting a new name when the current name is the default should succeed.
        String firstName = "myContext";
        context.setName(firstName);
        assertEquals(firstName, context.getName());

        // Setting the same name again is allowed (no state change, no exception).
        context.setName(firstName);
        assertEquals(firstName, context.getName());

        // Attempting to change the name to a different value should throw IllegalStateException.
        try {
            context.setName("otherContext");
            fail("Expected IllegalStateException when changing the context name after it has been set");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message contains the old name for clarity.
            assertTrue(e.getMessage().contains(firstName));
        }

        // The name should remain unchanged after the failed attempt.
        assertEquals(firstName, context.getName());
    }
}
