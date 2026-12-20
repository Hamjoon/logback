package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getName_11_STest {

    @Test
    public void testGetName() {
        // Create a new ContextBase instance
        ContextBase context = new ContextBase();

        // Verify the default name is null (ContextBase does not initialise it to CoreConstants.DEFAULT_CONTEXT_NAME)
        assertNull("The default context name should be null", context.getName());

        // Change the context name and verify the getter reflects the change
        String newName = "myCustomContext";
        context.setName(newName);
        assertEquals("The context name should reflect the value set via setName()", newName, context.getName());
    }
}
