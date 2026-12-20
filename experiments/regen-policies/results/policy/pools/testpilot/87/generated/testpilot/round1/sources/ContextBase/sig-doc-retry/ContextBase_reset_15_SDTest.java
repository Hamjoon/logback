package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_15_SDTest {

    @Test
    public void testReset() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a ContextBase instance with some state
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // a) store an arbitrary object
        String objectKey = "myObject";
        Object storedObject = new Object();
        context.putObject(objectKey, storedObject);
        assertSame("Object should be stored before reset", storedObject, context.getObject(objectKey));

        // b) store a property
        String propKey = "myProp";
        String propValue = "myValue";
        context.putProperty(propKey, propValue);
        assertEquals("Property should be stored before reset", propValue, context.getProperty(propKey));

        // c) register a shutdown‑hook LifeCycle (mocked)
        LifeCycle mockLifeCycle = Mockito.mock(LifeCycle.class);
        // The correct method name in ContextBase is `register`
        context.register(mockLifeCycle);
        // No interaction should have happened yet
        Mockito.verifyNoInteractions(mockLifeCycle);

        // ------------------------------------------------------------
        // 2. Invoke reset()
        // ------------------------------------------------------------
        context.reset();

        // ------------------------------------------------------------
        // 3. Verify that all mutable state has been cleared
        // ------------------------------------------------------------
        // a) object map must be empty and the previously stored object gone
        assertNull("Object map must be cleared after reset", context.getObject(objectKey));

        // Use reflection to inspect the internal object map (since there is no public accessor)
        Field objectMapField = ContextBase.class.getDeclaredField("objectMap");
        objectMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> objectMap = (Map<String, Object>) objectMapField.get(context);
        assertTrue("Internal object map should be empty after reset", objectMap.isEmpty());

        // b) properties must be cleared
        assertNull("Properties must be cleared after reset", context.getProperty(propKey));

        // c) the registered shutdown‑hook must have been removed.
        //    reset() does **not** invoke stop() on the LifeCycle; it merely
        //    deregisters the hook. Therefore the mock should still have no
        //    interactions.
        Mockito.verifyNoInteractions(mockLifeCycle);
    }
}
