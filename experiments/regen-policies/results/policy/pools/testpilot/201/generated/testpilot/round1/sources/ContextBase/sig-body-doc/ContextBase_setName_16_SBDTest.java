package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_SBDTest {

    @Test
    public void testSetName() {
        // 1. Setting a name for a fresh ContextBase should succeed
        ContextBase ctx = new ContextBase();
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // 2. Setting the same name again must be idempotent (no exception, name unchanged)
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // 3. Attempting to change the name to a different value must throw IllegalStateException
        try {
            ctx.setName("anotherContext");
            fail("Expected IllegalStateException when changing name from a non‑default value");
        } catch (IllegalStateException e) {
            // expected
        }

        // 4. If the current name is the default name, it can be changed
        ContextBase ctx2 = new ContextBase();
        // initially name is null, set to default explicitly
        ctx2.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx2.getName());

        // now change to a custom name – should be allowed
        ctx2.setName("customContext");
        assertEquals("customContext", ctx2.getName());

        // 5. Setting name to null after a non‑default name should also throw
        try {
            ctx2.setName(null);
            fail("Expected IllegalStateException when setting name to null after a non‑default name");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
