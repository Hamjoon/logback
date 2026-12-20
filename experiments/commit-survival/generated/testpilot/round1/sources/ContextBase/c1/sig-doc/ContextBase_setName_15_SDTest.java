package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_15_SDTest {

    @Test
    public void testSetName() {
        // 1. A newly created ContextBase has the default name.
        ContextBase context = new ContextBase();
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());

        // 2. Setting a new name when the current name is the default is allowed.
        String firstName = "myContext";
        context.setName(firstName);
        assertEquals(firstName, context.getName());

        // 3. Setting the same name again is also allowed (no exception).
        context.setName(firstName);
        assertEquals(firstName, context.getName());

        // 4. Attempting to change to a different name now must fail with IllegalStateException.
        try {
            context.setName("anotherContext");
            fail("Expected IllegalStateException when changing the context name after it has been set to a non‑default value.");
        } catch (IllegalStateException e) {
            // expected exception
            assertEquals("Context name has already been set to [myContext].", e.getMessage());
        }

        // 5. A fresh ContextBase can be set to the default name explicitly – this is a no‑op but should not fail.
        ContextBase freshContext = new ContextBase();
        freshContext.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, freshContext.getName());
    }
}
