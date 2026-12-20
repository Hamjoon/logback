package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getCopyOfPropertyMap_29_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() throws Exception {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        Model mockModel = org.mockito.Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Use reflection to inject a known properties map into the instance
        Field propsField = ModelInterpretationContext.class.getDeclaredField("propertiesMap");
        propsField.setAccessible(true);
        Map<String, String> originalMap = new HashMap<>();
        originalMap.put("key1", "value1");
        originalMap.put("key2", "value2");
        propsField.set(mic, originalMap);

        // Act: obtain a copy of the property map
        Map<String, String> copyMap = mic.getCopyOfPropertyMap();

        // Assert: the copy contains the same entries as the original
        assertEquals("Copy should have same size as original", originalMap.size(), copyMap.size());
        assertEquals("Copy should contain key1", "value1", copyMap.get("key1"));
        assertEquals("Copy should contain key2", "value2", copyMap.get("key2"));

        // Modify the copy and ensure the original map is unaffected (i.e., a true copy)
        copyMap.put("key3", "value3");
        assertFalse("Original map should not contain newly added key", originalMap.containsKey("key3"));
        assertEquals("Original map size should remain unchanged", 2, originalMap.size());

        // Also verify that changes to the original after the copy do not affect the previously obtained copy
        originalMap.put("key4", "value4");
        assertFalse("Previously obtained copy should not contain newly added key in original", copyMap.containsKey("key4"));
    }
}
