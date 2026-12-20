package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_SBTest {

    @Test
    public void testSetName() {
        // -----------------------------------------------------------------
        // 1. Normal naming from the default (null) context name
        // -----------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // the default name should be null (no default constant is set)
        assertNull(ctx.getName());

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
        // 2. Naming with a null value (allowed when the current name is null)
        // -----------------------------------------------------------------
        ContextBase ctxNull = new ContextBase();

        // initial name is null
        assertNull(ctxNull.getName());

        // set name to null – allowed because the current name is null
        ctxNull.setName(null);
        assertNull(ctxNull.getName());

        // idempotent null naming
        ctxNull.setName(null);
        assertNull(ctxNull.getName());

        // after a null name, a non‑null name is now allowed
        ctxNull.setName("nonNull");
        assertEquals("nonNull", ctxNull.getName());

        // further attempts to change to a different name must fail
        try {
            ctxNull.setName("another");
            fail("Expected IllegalStateException when renaming an already named context");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
