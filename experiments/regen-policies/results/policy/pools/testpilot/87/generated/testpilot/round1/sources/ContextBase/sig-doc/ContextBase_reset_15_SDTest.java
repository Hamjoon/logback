package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_15_SDTest {

    @Test
    public void testReset() {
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
        context.registerShutdownHook(mockLifeCycle);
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
        assertTrue("Internal object map should be empty after reset", context.getObjectMap().isEmpty());

        // b) properties must be cleared
        assertNull("Properties must be cleared after reset", context.getProperty(propKey));

        // c) the registered shutdown‑hook must have been removed.
        //    reset() does **not** invoke stop() on the LifeCycle; it merely
        //    deregisters the hook. Therefore the mock should still have no
        //    interactions.
        Mockito.verifyNoInteractions(mockLifeCycle);
    }
}
