package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_15_SBDTest {

    @Test
    public void testSetName() {
        // --------------------------------------------------------------------
        // Scenario 1: name is null, set to default, then change to a custom name
        // --------------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // setting to the default name is allowed when the current name is null
        ctx.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx.getName());

        // after a default name we may change to any other name
        ctx.setName("myApp");
        assertEquals("myApp", ctx.getName());

        // idempotent: setting the same name again must not change anything nor throw
        ctx.setName("myApp");
        assertEquals("myApp", ctx.getName());

        // trying to change to a different name now must fail
        try {
            ctx.setName("anotherApp");
            fail("Expected IllegalStateException when changing name after it has been set to a non‑default value");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // --------------------------------------------------------------------
        // Scenario 2: name is null, set directly to a non‑default name
        // --------------------------------------------------------------------
        ContextBase ctx2 = new ContextBase();

        ctx2.setName("first");
        assertEquals("first", ctx2.getName());

        // idempotent set of the same name
        ctx2.setName("first");
        assertEquals("first", ctx2.getName());

        // setting null after a non‑default name should also be rejected
        try {
            ctx2.setName(null);
            fail("Expected IllegalStateException when setting null after a non‑default name");
        } catch (IllegalStateException expected) {
            // expected exception
        }
    }
}
