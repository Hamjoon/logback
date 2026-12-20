package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ContextBase_setName_16_SDTest {

    @Test
    public void testSetName() {
        // Create a fresh context – it should have the default name.
        ContextBase ctx = new ContextBase();
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx.getName());

        // Setting a new name when the current name is the default should succeed.
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // Setting the same name again is allowed (no exception).
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());

        // Changing the name to a different value should throw IllegalStateException.
        try {
            ctx.setName("otherContext");
            fail("Expected IllegalStateException when attempting to change an already set context name");
        } catch (IllegalStateException e) {
            // Verify that the exception message mentions the existing name.
            assertThat(e.getMessage(), Matchers.containsString("already has a name"));
        }
    }
}
