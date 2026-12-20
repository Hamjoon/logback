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

        // a shutdown hook (the field is private – we set it via reflection)
        Field hookField = ContextBase.class.getDeclaredField("shutdownHook");
        hookField.setAccessible(true);
        Thread dummyHook = new Thread(() -> { /* no‑op */ });
        hookField.set(ctx, dummyHook);
        Object hookBefore = hookField.get(ctx);
        assertNotNull("shutdownHook should be set before reset", hookBefore);

        // a LifeCycle component that we can verify is stopped
        LifeCycle mockLifeCycle = Mockito.mock(LifeCycle.class);
        // register the component using the public API
        ctx.register(mockLifeCycle);
        // sanity check – the manager should contain the component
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
