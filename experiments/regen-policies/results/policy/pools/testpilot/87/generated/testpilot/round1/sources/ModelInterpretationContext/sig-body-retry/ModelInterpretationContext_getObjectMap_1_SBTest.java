package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#getObjectMap()}.
 */
public class ModelInterpretationContext_getObjectMap_1_SBTest {

    @Test
    public void testGetObjectMap() {
        // Create a minimal Context required by the ModelInterpretationContext constructor
        Context context = new ContextBase();

        // Create a fresh interpretation context using the required constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // The map should be non‑null and initially empty
        Map<String, Object> map1 = mic.getObjectMap();
        assertNotNull("Object map should not be null", map1);
        assertTrue("Object map should be empty initially", map1.isEmpty());

        // Put a value into the map
        String key = "testKey";
        Object value = new Object();
        map1.put(key, value);

        // Retrieve the map again and verify it reflects the change
        Map<String, Object> map2 = mic.getObjectMap();
        assertSame("Subsequent calls should return the same map instance", map1, map2);
        assertEquals("Map should contain the inserted entry", value, map2.get(key));
        assertTrue("Map should report the key as present", map2.containsKey(key));
        assertEquals("Map size should be 1 after insertion", 1, map2.size());
    }
}
