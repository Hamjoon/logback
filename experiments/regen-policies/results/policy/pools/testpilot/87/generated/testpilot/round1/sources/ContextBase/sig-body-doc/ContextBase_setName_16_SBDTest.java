package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_SBDTest {

    @Test
    public void testSetName() {
        // 1. Setting a name when none is set should succeed
        ContextBase ctx = new ContextBase();
        assertNull("Initial context name should be null", ctx.getName());

        ctx.setName("myContext");
        assertEquals("Context name should be set to the provided value", "myContext", ctx.getName());

        // 2. Setting the same name again is idempotent (no exception, name unchanged)
        ctx.setName("myContext");
        assertEquals("Context name should remain unchanged after idempotent set", "myContext", ctx.getName());

        // 3. Attempting to change the name to a different value should throw IllegalStateException
        try {
            ctx.setName("anotherContext");
            fail("Expected IllegalStateException when changing name from a non‑default value");
        } catch (IllegalStateException e) {
            // expected
        }

        // 4. If the current name is the default context name, it can be changed
        ContextBase ctx2 = new ContextBase();
        ctx2.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals("Context name should be the default after setting it", CoreConstants.DEFAULT_CONTEXT_NAME, ctx2.getName());

        // now change to a custom name – this must be allowed
        ctx2.setName("customContext");
        assertEquals("Context name should be changed from default to custom", "customContext", ctx2.getName());
    }
}
