package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getName_10_STest {

    @Test
    public void testGetName() {
        // Create a new ContextBase instance
        ContextBase context = new ContextBase();

        // Verify the default name is null (ContextBase does not assign a default name)
        assertNull("Default context name should be null when not set", context.getName());

        // Verify the constant value itself (just for completeness)
        assertEquals("CoreConstants.DEFAULT_CONTEXT_NAME should be 'default'",
                "default", CoreConstants.DEFAULT_CONTEXT_NAME);

        // Change the context name
        String newName = "myCustomContext";
        context.setName(newName);

        // Verify that getName returns the newly set name
        assertEquals("Context name should reflect the value set via setName()", newName, context.getName());
    }
}
