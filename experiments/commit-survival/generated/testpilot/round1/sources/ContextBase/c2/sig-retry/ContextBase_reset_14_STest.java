package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextListener;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_14_STest {

    @Test
    public void testReset() {
        // ------------------------------------------------------------
        // 1. Prepare a ContextBase with state that should be cleared.
        // ------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // a) a property
        ctx.putProperty("myKey", "myValue");
        assertEquals("myValue", ctx.getProperty("myKey"));

        // b) a status entry
        ctx.getStatusManager().add(new InfoStatus("some status", this));
        assertFalse(ctx.getStatusManager().getCopyOfStatusList().isEmpty());

        // c) a context‑event listener
        ContextListener listener = Mockito.mock(ContextListener.class);
        ctx.addListener(listener);

        // fire a reset event to make sure the listener is really registered
        ctx.fireOnReset();
        Mockito.verify(listener).onReset(Mockito.any(Context.class));

        // ------------------------------------------------------------
        // 2. Reset the context.
        // ------------------------------------------------------------
        ctx.reset();

        // ------------------------------------------------------------
        // 3. Verify that all mutable state has been cleared.
        // ------------------------------------------------------------
        // a) property map cleared
        assertNull("Property map should be cleared after reset", ctx.getProperty("myKey"));

        // b) status manager cleared
        assertTrue("Status manager should be empty after reset",
                ctx.getStatusManager().getCopyOfStatusList().isEmpty());

        // c) listeners removed – fire another event and ensure no interaction
        Mockito.reset(listener); // clear previous interactions
        ctx.fireOnReset();
        Mockito.verifyNoInteractions(listener);
    }
}
