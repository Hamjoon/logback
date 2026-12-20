package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_SBTest {

    @Test
    public void testSetName() {
        // -----------------------------------------------------------------
        // 1. Normal naming from the default context name
        // -----------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // the default name should be CoreConstants.DEFAULT_CONTEXT_NAME
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx.getName());

        // first assignment – should succeed
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // idempotent naming – same name again must be a no‑op
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // trying to change the name after it has been set must fail
        try {
            ctx.setName("otherContext");
            fail("Expected IllegalStateException when renaming an already named context");
        } catch (IllegalStateException e) {
            // expected
        }

        // -----------------------------------------------------------------
        // 2. Naming with a null value (allowed only when the current name is
        //    the default or null)
        // -----------------------------------------------------------------
        ContextBase ctxNull = new ContextBase();

        // set name to null – allowed because the current name is the default
        ctxNull.setName(null);
        assertNull(ctxNull.getName());

        // idempotent null naming
        ctxNull.setName(null);
        assertNull(ctxNull.getName());

        // any non‑null name now must be rejected
        try {
            ctxNull.setName("nonNull");
            fail("Expected IllegalStateException when setting a non‑null name after a null name");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
