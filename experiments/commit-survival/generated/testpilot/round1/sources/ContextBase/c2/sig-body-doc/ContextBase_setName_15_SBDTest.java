package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_15_SBDTest {

    @Test
    public void testSetName() {
        // 1. Setting a name for a fresh context should succeed
        ContextBase ctx1 = new ContextBase();
        ctx1.setName("myContext");
        assertEquals("myContext", ctx1.getName());

        // 2. Setting the same name again must be idempotent (no exception, same value)
        ctx1.setName("myContext");
        assertEquals("myContext", ctx1.getName());

        // 3. A context whose name is the default can be renamed
        ContextBase ctx2 = new ContextBase();
        ctx2.setName(CoreConstants.DEFAULT_CONTEXT_NAME); // "default"
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx2.getName());

        ctx2.setName("newNameAfterDefault");
        assertEquals("newNameAfterDefault", ctx2.getName());

        // 4. Once a non‑default name is set, attempting to change it must throw IllegalStateException
        ContextBase ctx3 = new ContextBase();
        ctx3.setName("firstName");
        assertEquals("firstName", ctx3.getName());

        try {
            ctx3.setName("secondName");
            fail("Expected IllegalStateException when changing a non‑default name");
        } catch (IllegalStateException e) {
            // expected exception
            assertEquals("Context has been already given a name", e.getMessage());
        }
    }
}
