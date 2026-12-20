package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getObjectMap()}.
 */
public class ModelInterpretationContext_getObjectMap_1_SBTest {

    @Test
    public void testGetObjectMap() {
        // Arrange: create a real ModelInterpretationContext with minimal required collaborators.
        Context context = new ContextBase();                     // a concrete Context implementation
        Model model = Mockito.mock(Model.class);                 // the model is not used in this test
        ModelInterpretationContext mic = new ModelInterpretationContext(context, model);

        // Act: retrieve the object map.
        Map<String, Object> objectMap = mic.getObjectMap();

        // Assert: the map is non‑null, initially empty, and the same instance is returned on subsequent calls.
        assertNotNull("Object map should not be null", objectMap);
        assertTrue("Object map should be initially empty", objectMap.isEmpty());
        assertSame("Subsequent calls should return the same map instance", objectMap, mic.getObjectMap());

        // Act: modify the map.
        objectMap.put("testKey", "testValue");

        // Assert: the modification is reflected when the map is obtained again.
        assertEquals("testValue", mic.getObjectMap().get("testKey"));
        assertEquals("Map size should be 1 after insertion", 1, mic.getObjectMap().size());
    }
}
