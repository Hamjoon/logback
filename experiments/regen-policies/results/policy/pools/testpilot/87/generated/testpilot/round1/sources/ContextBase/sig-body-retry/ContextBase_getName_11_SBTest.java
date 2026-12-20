package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getName_11_SBTest {

    @Test
    public void testGetName() {
        // Create a new ContextBase instance
        ContextBase context = new ContextBase();

        // By default ContextBase does not assign a name; it should be null
        assertNull("Default context name should be null before any explicit set",
                context.getName());

        // Set the name to the default defined in CoreConstants and verify
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals("After setting, name should match CoreConstants.DEFAULT_CONTEXT_NAME",
                CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());

        // Change the context name to a custom value
        String newName = "myCustomContext";
        context.setName(newName);

        // Verify that getName returns the newly set name
        assertEquals("Context name should reflect the value set via setName()", newName, context.getName());
    }
}
