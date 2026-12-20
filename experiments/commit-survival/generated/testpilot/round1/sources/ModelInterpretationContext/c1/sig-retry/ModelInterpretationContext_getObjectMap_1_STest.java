package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getObjectMap_1_STest {

    @Test
    public void testGetObjectMap() {
        // Arrange – create a ModelInterpretationContext with the minimal required dependency
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act – add a couple of objects directly into the internal map
        Map<String, Object> objectMap = mic.getObjectMap();
        objectMap.put("stringKey", "stringValue");
        objectMap.put("intKey", Integer.valueOf(42));

        // Assert – the map contains exactly the objects we added
        assertEquals("Map should contain exactly two entries", 2, objectMap.size());
        assertEquals("stringValue", objectMap.get("stringKey"));
        assertEquals(Integer.valueOf(42), objectMap.get("intKey"));
    }
}
