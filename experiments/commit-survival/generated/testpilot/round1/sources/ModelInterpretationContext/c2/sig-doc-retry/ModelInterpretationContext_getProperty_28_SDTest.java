package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_28_SDTest {

    @Test
    public void testGetProperty() {
        // Mock a Context that will be used as the fallback property source
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the ModelInterpretationContext using the constructor that accepts a Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Populate the local properties map – the public API exposes the map via getPropertyMap()
        Map<String, String> localProps = mic.getPropertyMap();
        localProps.put("localKey", "localValue");

        // 1. Property found in the local map should be returned
        assertEquals("localValue", mic.getProperty("localKey"));

        // 2. Property not in the local map but present in the Context should be delegated
        assertEquals("ctxValue", mic.getProperty("ctxKey"));

        // 3. Property absent from both sources should return null
        assertNull(mic.getProperty("missingKey"));
    }
}
