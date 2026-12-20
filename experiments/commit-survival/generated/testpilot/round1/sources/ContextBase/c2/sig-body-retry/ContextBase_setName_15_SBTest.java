package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_15_SBTest {

    @Test
    public void testSetName() {
        ContextBase context = new ContextBase();

        // 1. Initially the context should have no name (null)
        assertNull("Context name should be null before being set", context.getName());

        // 2. Set a new name – should succeed
        String firstName = "myContext";
        context.setName(firstName);
        assertEquals(firstName, context.getName());

        // 3. Setting the same name again is idempotent – no exception and name unchanged
        context.setName(firstName);
        assertEquals(firstName, context.getName());

        // 4. Attempting to change the name to a different value must throw IllegalStateException
        try {
            context.setName("anotherContext");
            fail("Expected IllegalStateException when changing an already set name");
        } catch (IllegalStateException e) {
            // expected
            assertEquals("Context has been already given a name", e.getMessage());
        }

        // 5. Verify that after the exception the original name is still intact
        assertEquals(firstName, context.getName());
    }
}
