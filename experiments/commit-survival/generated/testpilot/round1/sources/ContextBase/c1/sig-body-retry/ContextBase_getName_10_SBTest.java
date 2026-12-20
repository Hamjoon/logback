package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getName_10_SBTest {

    @Test
    public void testGetName() {
        // Create a new ContextBase instance
        ContextBase context = new ContextBase();

        // The default name of a freshly created ContextBase is null
        assertNull("Default context name should be null", context.getName());

        // Change the context name and verify the getter reflects the change
        String newName = "myCustomContext";
        context.setName(newName);
        assertEquals("Context name should reflect the value set via setName()", newName, context.getName());
    }
}
