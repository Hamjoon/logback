package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#getObjectMap()}.
 */
public class ModelInterpretationContext_getObjectMap_1_STest {

    @Test
    public void testGetObjectMap() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: obtain the internal map and put a couple of objects into it directly
        Map<String, Object> objectMap = mic.getObjectMap();
        objectMap.put("stringKey", "stringValue");
        objectMap.put("intKey", Integer.valueOf(42));

        // Retrieve the map again (the same instance)
        Map<String, Object> retrievedMap = mic.getObjectMap();

        // Assert: map is not null and contains the expected entries
        assertNotNull("The object map should not be null", retrievedMap);
        assertEquals("The map should contain exactly two entries", 2, retrievedMap.size());
        assertEquals("stringValue", retrievedMap.get("stringKey"));
        assertEquals(Integer.valueOf(42), retrievedMap.get("intKey"));
    }
}
