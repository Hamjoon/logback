package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_SDTest {

    @Test
    public void testSetName() {
        // Create a fresh ContextBase – its name should be null (no default is assigned by the constructor).
        ContextBase context = new ContextBase();
        assertNull("A newly created ContextBase should have a null name", context.getName());

        // Setting a new name when the current name is null should succeed.
        String firstName = "myContext";
        context.setName(firstName);
        assertEquals("The name should be set to the first value provided", firstName, context.getName());

        // Setting the same name again is allowed (no state change, no exception).
        context.setName(firstName);
        assertEquals("Re‑setting the same name must leave the name unchanged", firstName, context.getName());

        // Attempting to change the name to a different value should throw IllegalStateException.
        try {
            context.setName("otherContext");
            fail("Expected IllegalStateException when changing the context name after it has been set");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message contains the old name for clarity.
            assertTrue("Exception message should contain the original name",
                       e.getMessage() != null && e.getMessage().contains(firstName));
        }

        // The name should remain unchanged after the failed attempt.
        assertEquals("The name must remain the original after a failed rename attempt", firstName, context.getName());
    }
}
