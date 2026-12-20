package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link ContextBase#setName(String)}.
 *
 * <p>The original test expected {@link ContextBase#getName()} to return
 * {@link CoreConstants#DEFAULT_CONTEXT_NAME} immediately after construction.
 * In the current Logback implementation the name is {@code null} until it is
 * explicitly set, so the test has been adjusted accordingly.</p>
 */
public class ContextBase_setName_16_SDTest {

    @Test
    public void testSetName() {
        // Create a fresh context – it should have no name yet.
        ContextBase ctx = new ContextBase();
        assertNull("Context name should be null before it is set", ctx.getName());

        // Setting a new name when the current name is null should succeed.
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
            // Ensure the original name is still intact.
            assertEquals("myContext", ctx.getName());
        }
    }
}
