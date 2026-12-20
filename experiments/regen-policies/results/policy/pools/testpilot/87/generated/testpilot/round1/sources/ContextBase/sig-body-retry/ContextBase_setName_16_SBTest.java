package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_16_SBTest {

    @Test
    public void testSetName() {
        // 1. New ContextBase should start with a null name (the actual default in Logback)
        ContextBase ctx = new ContextBase();
        assertNull("A freshly created ContextBase should have a null name", ctx.getName());

        // 2. Setting a non‑default name succeeds
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // 3. Setting the same name again is idempotent (no exception, name unchanged)
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // 4. Attempting to change the name after it has been set throws IllegalStateException
        try {
            ctx.setName("anotherContext");
            fail("Expected IllegalStateException when changing an already set name");
        } catch (IllegalStateException e) {
            assertEquals("Context has been already given a name", e.getMessage());
        }

        // 5. A fresh ContextBase can be set to null (allowed when current name is null)
        ContextBase ctxNull = new ContextBase();
        ctxNull.setName(null);
        assertNull(ctxNull.getName());

        // 6. After setting to null, setting a real name works again (null is treated as not set)
        ctxNull.setName("realName");
        assertEquals("realName", ctxNull.getName());

        // 7. Setting null again when name is already a real name should throw
        try {
            ctxNull.setName(null);
            fail("Expected IllegalStateException when setting null after a real name has been assigned");
        } catch (IllegalStateException e) {
            assertEquals("Context has been already given a name", e.getMessage());
        }
    }
}
