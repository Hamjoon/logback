package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ContextBase_reset_15_SBTest {

    @Test
    public void testReset() throws Exception {
        // Create a ContextBase instance
        ContextBase context = new ContextBase();

        // ---- 1. Populate property and object maps ----
        context.putProperty("myKey", "myValue");
        context.putObject("objKey", new Object());

        assertEquals("myValue", context.getProperty("myKey"));
        assertNotNull(context.getObject("objKey"));

        // ---- 2. Register a LifeCycle component and verify it will be stopped ----
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);
        // register adds the component to the internal LifeCycleManager
        context.register(mockComponent);

        // ---- 3. Install the shutdown hook (protected method) ----
        Method addShutdownHook = ContextBase.class.getDeclaredMethod("addShutdownHook");
        addShutdownHook.setAccessible(true);
        addShutdownHook.invoke(context);

        // Verify that the private shutdownHook field is non‑null before reset
        Field shutdownHookField = ContextBase.class.getDeclaredField("shutdownHook");
        shutdownHookField.setAccessible(true);
        Object hookBefore = shutdownHookField.get(context);
        assertNotNull("Shutdown hook should be installed before reset", hookBefore);

        // ---- 4. Perform reset ----
        context.reset();

        // ---- 5. Verify property and object maps are cleared ----
        assertNull("Property map should be cleared after reset", context.getProperty("myKey"));
        assertNull("Object map should be cleared after reset", context.getObject("objKey"));

        // ---- 6. Verify LifeCycle component was stopped ----
        Mockito.verify(mockComponent).stop();

        // ---- 7. Verify shutdown hook was removed (field set to null) ----
        Object hookAfter = shutdownHookField.get(context);
        assertNull("Shutdown hook should be cleared after reset", hookAfter);
    }
}
