package ch.qos.logback.core;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class ContextBase_reset_15_SDTest {

    @Test
    public void testReset() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a ContextBase instance with data in all mutable fields
        // ------------------------------------------------------------
        // Use LoggerContext (subclass of ContextBase) because it exposes
        // the registerShutdownHook() method.
        ContextBase context = new LoggerContext();

        // a) object map entry
        context.putObject("myObject", "someValue");
        // b) property entry
        context.putProperty("myProp", "propValue");
        // c) a status entry
        StatusManager sm = context.getStatusManager();
        sm.add(new InfoStatus("test status", this));
        // d) register a shutdown hook (the hook thread is stored in a private field)
        ((LoggerContext) context).registerShutdownHook();

        // ------------------------------------------------------------
        // 2. Verify that the data is really present before reset
        // ------------------------------------------------------------
        // object map
        Field objectMapField = ContextBase.class.getDeclaredField("objectMap");
        objectMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> objectMap = (Map<String, Object>) objectMapField.get(context);
        assertEquals("object map should contain the entry before reset", 1, objectMap.size());

        // property map
        Field propertyMapField = ContextBase.class.getDeclaredField("propertyMap");
        propertyMapField.setAccessible(true);
        Properties propertyMap = (Properties) propertyMapField.get(context);
        assertEquals("property map should contain the entry before reset", 1, propertyMap.size());

        // shutdown hook
        Field shutdownHookField = ContextBase.class.getDeclaredField("shutdownHook");
        shutdownHookField.setAccessible(true);
        Thread shutdownHook = (Thread) shutdownHookField.get(context);
        assertNotNull("shutdown hook should be registered before reset", shutdownHook);

        // status manager
        assertFalse("status manager should contain a status before reset",
                sm.getCopyOfStatusList().isEmpty());

        // ------------------------------------------------------------
        // 3. Call reset()
        // ------------------------------------------------------------
        context.reset();

        // ------------------------------------------------------------
        // 4. Verify that everything has been cleared / nulled
        // ------------------------------------------------------------
        // object map cleared
        @SuppressWarnings("unchecked")
        Map<String, Object> objectMapAfter = (Map<String, Object>) objectMapField.get(context);
        assertTrue("object map must be empty after reset", objectMapAfter.isEmpty());

        // property map cleared
        Properties propertyMapAfter = (Properties) propertyMapField.get(context);
        assertTrue("property map must be empty after reset", propertyMapAfter.isEmpty());

        // shutdown hook removed
        Thread shutdownHookAfter = (Thread) shutdownHookField.get(context);
        assertNull("shutdown hook must be null after reset", shutdownHookAfter);

        // status manager reset
        assertTrue("status manager must be empty after reset",
                sm.getCopyOfStatusList().isEmpty());
    }
}
