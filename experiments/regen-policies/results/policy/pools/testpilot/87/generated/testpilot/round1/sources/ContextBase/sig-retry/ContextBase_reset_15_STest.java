package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_15_STest {

    @Test
    public void testReset() {
        // Arrange: create a context and populate it with state
        ContextBase ctx = new ContextBase();

        // put an object into the context
        String key = "testKey";
        String value = "testValue";
        ctx.putObject(key, value);
        assertEquals("Object should be stored before reset", value, ctx.getObject(key));

        // add a status to the status manager
        ctx.getStatusManager().add(new InfoStatus("initial status", ctx));
        assertFalse("Status manager should contain a status before reset",
                ctx.getStatusManager().getCopyOfStatusList().isEmpty());

        // Act: reset the context
        ctx.reset();

        // Assert: the object map is cleared
        assertNull("Object map should be cleared after reset", ctx.getObject(key));

        // Assert: the status manager is cleared
        assertTrue("Status manager should be empty after reset",
                ctx.getStatusManager().getCopyOfStatusList().isEmpty());
    }
}
