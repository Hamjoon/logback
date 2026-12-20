package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getName_10_SBTest {

    @Test
    public void testGetName() {
        // Create a new ContextBase instance
        ContextBase context = new ContextBase();

        // Verify the default name is the one defined in CoreConstants
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());

        // Change the context name and verify the getter reflects the change
        String newName = "myCustomContext";
        context.setName(newName);
        assertEquals(newName, context.getName());
    }
}
