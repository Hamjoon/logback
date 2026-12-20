package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getObjectMap_1_SBTest {

    @Test
    public void testGetObjectMap() {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Act: retrieve the object map
        Map<String, Object> objectMap = mic.getObjectMap();

        // Assert: the map should be non‑null and initially empty
        assertNotNull("Object map should not be null", objectMap);
        assertTrue("Object map should be empty initially", objectMap.isEmpty());

        // Act: put a value into the map
        String testKey = "sampleKey";
        Object testValue = new Object();
        objectMap.put(testKey, testValue);

        // Assert: the same value should be visible via a fresh call to getObjectMap()
        Map<String, Object> freshMap = mic.getObjectMap();
        assertSame("Value retrieved from fresh map should be the same instance",
                testValue, freshMap.get(testKey));
        assertEquals("Map size should be 1 after insertion", 1, freshMap.size());
    }
}
