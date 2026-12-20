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

        // Act: put a couple of objects into the context
        mic.putObject("stringKey", "stringValue");
        mic.putObject("intKey", Integer.valueOf(42));

        // Retrieve the map
        Map<String, Object> objectMap = mic.getObjectMap();

        // Assert: map is not null and contains the expected entries
        assertNotNull("The object map should not be null", objectMap);
        assertEquals("The map should contain exactly two entries", 2, objectMap.size());
        assertEquals("stringValue", objectMap.get("stringKey"));
        assertEquals(Integer.valueOf(42), objectMap.get("intKey"));
    }
}
