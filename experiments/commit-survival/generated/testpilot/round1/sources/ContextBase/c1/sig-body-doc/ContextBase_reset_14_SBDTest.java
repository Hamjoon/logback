package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_14_SBDTest {

    @Test
    public void testReset() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a ContextBase and populate it with state
        // ------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // a property
        ctx.putProperty("myKey", "myValue");
        assertEquals("myValue", ctx.getProperty("myKey"));

        // an object
        Object myObj = new Object();
        ctx.putObject("myObj", myObj);
        assertSame(myObj, ctx.getObject("myObj"));

        // a shutdown hook (a dummy thread created by the API)
        ctx.addShutdownHook(new Runnable() {
            @Override public void run() { /* no‑op */ }
        });
        // the hook is stored in a private field – we will check it later
        Field hookField = ContextBase.class.getDeclaredField("shutdownHook");
        hookField.setAccessible(true);
        Object hookBefore = hookField.get(ctx);
        assertNotNull("shutdownHook should be set before reset", hookBefore);

        // a LifeCycle component that we can verify is stopped
        LifeCycle mockLifeCycle = Mockito.mock(LifeCycle.class);
        ctx.getLifeCycleManager().add(mockLifeCycle);
        // sanity check that the manager knows about it
        assertTrue(ctx.getLifeCycleManager().contains(mockLifeCycle));

        // ------------------------------------------------------------
        // Act – invoke reset()
        // ------------------------------------------------------------
        ctx.reset();

        // ------------------------------------------------------------
        // Assert – all state must be cleared
        // ------------------------------------------------------------
        // 1. property map cleared
        assertNull("property should be cleared after reset", ctx.getProperty("myKey"));

        // 2. object map cleared
        assertNull("object should be cleared after reset", ctx.getObject("myObj"));

        // 3. shutdown hook removed (private field set to null)
        Object hookAfter = hookField.get(ctx);
        assertNull("shutdownHook should be cleared after reset", hookAfter);

        // 4. LifeCycle components stopped and removed
        Mockito.verify(mockLifeCycle, Mockito.times(1)).stop();
        assertFalse("LifeCycleManager should no longer contain the mock after reset",
                ctx.getLifeCycleManager().contains(mockLifeCycle));
    }
}
