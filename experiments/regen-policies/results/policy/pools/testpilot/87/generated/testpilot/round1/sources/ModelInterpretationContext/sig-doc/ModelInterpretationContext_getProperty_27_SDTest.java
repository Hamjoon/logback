package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_27_SDTest {

    @Test
    public void testGetProperty() throws Exception {
        // Mock a Context that returns a value for a key not present in the local map
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the ModelInterpretationContext with the mocked Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to inject a property into the private propertiesMap
        Field mapField = ModelInterpretationContext.class.getDeclaredField("propertiesMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> propertiesMap = (Map<String, String>) mapField.get(mic);
        propertiesMap.put("localKey", "localValue");

        // 1. The key is present in the local properties map → should return the local value
        assertEquals("localValue", mic.getProperty("localKey"));

        // 2. The key is not in the local map but is present in the Context → should delegate to Context
        assertEquals("ctxValue", mic.getProperty("ctxKey"));

        // 3. The key is absent everywhere → should return null
        assertNull(mic.getProperty("missingKey"));
    }
}
