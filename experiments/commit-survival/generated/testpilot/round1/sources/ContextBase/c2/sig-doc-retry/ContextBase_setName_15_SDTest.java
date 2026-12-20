package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_15_SDTest {

    @Test
    public void testSetName() {
        // 1. A newly created ContextBase has no name (null).
        ContextBase ctx = new ContextBase();
        assertNull("A fresh ContextBase should have a null name", ctx.getName());

        // 2. Setting a new, non‑default name is allowed.
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // 3. Setting the same name again is also allowed (no exception).
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // 4. Changing the name to a different value now must fail.
        try {
            ctx.setName("otherContext");
            fail("Expected IllegalStateException when changing an already‑set context name");
        } catch (IllegalStateException e) {
            // expected – test passes
        }

        // 5. A fresh ContextBase can be explicitly set to the default name.
        ContextBase ctx2 = new ContextBase();
        ctx2.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx2.getName());

        // 6. Setting the default name again (same value) must not throw.
        ctx2.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx2.getName());
    }
}
