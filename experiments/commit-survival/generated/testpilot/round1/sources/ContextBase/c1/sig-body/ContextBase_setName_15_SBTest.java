package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_setName_15_SBTest {

    @Test
    public void testSetName() {
        ContextBase context = new ContextBase();

        // 1. Initial state: name should be null or the default constant.
        // We accept either because the implementation treats both as “unset”.
        String initialName = context.getName();
        assertTrue(initialName == null || CoreConstants.DEFAULT_CONTEXT_NAME.equals(initialName));

        // 2. Set a new name – should succeed.
        String firstName = "myContext";
        context.setName(firstName);
        assertEquals(firstName, context.getName());

        // 3. Setting the same name again – should be idempotent and not throw.
        context.setName(firstName);
        assertEquals(firstName, context.getName());

        // 4. Attempt to change to a different name – should throw IllegalStateException.
        try {
            context.setName("otherContext");
            fail("Expected IllegalStateException when changing an already‑named context");
        } catch (IllegalStateException e) {
            // expected exception
            assertEquals("Context has been already given a name", e.getMessage());
        }

        // 5. Verify that the name has not changed after the failed attempt.
        assertEquals(firstName, context.getName());
    }
}
