package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextBase_reset_15_SBDTest {

    @Test
    public void testReset() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a ContextBase and populate its internal state
        // ------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // put an object and a property
        Object dummyObject = new Object();
        ctx.putObject("myObj", dummyObject);
        ctx.putProperty("myProp", "myValue");

        // add a shutdown hook (the hook itself does nothing)
        Runnable hook = () -> { /* no‑op */ };
        // The public addShutdownHook(Runnable) method no longer exists.
        // Populate the internal shutdown‑hook structures via reflection.
        Field shutdownHookListField = ContextBase.class.getDeclaredField("shutdownHookList");
        shutdownHookListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Runnable> shutdownHookList = (List<Runnable>) shutdownHookListField.get(ctx);
        shutdownHookList.add(hook);

        // also set the flag that a shutdown hook has been added
        Field shutdownHookAddedField = ContextBase.class.getDeclaredField("shutdownHookAdded");
        shutdownHookAddedField.setAccessible(true);
        shutdownHookAddedField.setBoolean(ctx, true);

        // add a mock LifeCycle component so we can verify that stop() is called
        LifeCycle mockLifeCycle = Mockito.mock(LifeCycle.class);
        // ContextBase no longer exposes LifeCycleManager.add(...); use the public register(...) method.
        ctx.register(mockLifeCycle);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        ctx.reset();

        // ------------------------------------------------------------
        // Assert – internal maps are cleared
        // ------------------------------------------------------------
        Field objectMapField = ContextBase.class.getDeclaredField("objectMap");
        objectMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> objectMap = (Map<String, Object>) objectMapField.get(ctx);
        assertTrue("objectMap should be empty after reset", objectMap.isEmpty());

        Field propertyMapField = ContextBase.class.getDeclaredField("propertyMap");
        propertyMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> propertyMap = (Map<String, String>) propertyMapField.get(ctx);
        assertTrue("propertyMap should be empty after reset", propertyMap.isEmpty());

        // ------------------------------------------------------------
        // Assert – shutdown‑hook related state is cleared
        // ------------------------------------------------------------
        boolean shutdownHookAdded = (boolean) shutdownHookAddedField.get(ctx);
        assertFalse("shutdownHookAdded flag should be false after reset", shutdownHookAdded);

        @SuppressWarnings("unchecked")
        List<Runnable> shutdownHookListAfterReset = (List<Runnable>) shutdownHookListField.get(ctx);
        assertTrue("shutdownHookList should be empty after reset", shutdownHookListAfterReset.isEmpty());

        // ------------------------------------------------------------
        // Assert – LifeCycle components have been stopped
        // ------------------------------------------------------------
        Mockito.verify(mockLifeCycle, Mockito.times(1)).stop();
    }
}
