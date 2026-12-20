package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#getObjectMap()}.
 */
public class ModelInterpretationContext_getObjectMap_1_STest {

    @Test
    public void testGetObjectMap() {
        // Arrange: create a fresh ModelInterpretationContext.
        // Most Logback classes have a no‑arg constructor; if a Context is required,
        // the default constructor will initialise an internal empty Context.
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Act: retrieve the object map.
        Map<String, Object> objectMap = mic.getObjectMap();

        // Assert: the map must be non‑null and initially empty.
        assertNotNull("Object map should not be null", objectMap);
        assertTrue("Object map should be empty initially", objectMap.isEmpty());

        // Act: put a value into the map.
        String testKey = "myKey";
        String testValue = "myValue";
        objectMap.put(testKey, testValue);

        // Assert: the same map instance is returned on subsequent calls.
        assertSame("Subsequent calls should return the same map instance",
                objectMap, mic.getObjectMap());

        // Assert: the inserted entry is visible through the context.
        assertEquals("Value retrieved from context should match the inserted value",
                testValue, mic.getObjectMap().get(testKey));

        // Cleanup: remove the entry to keep the context clean for any other tests.
        mic.getObjectMap().remove(testKey);
        assertFalse("Map should no longer contain the test key after removal",
                mic.getObjectMap().containsKey(testKey));
    }
}
