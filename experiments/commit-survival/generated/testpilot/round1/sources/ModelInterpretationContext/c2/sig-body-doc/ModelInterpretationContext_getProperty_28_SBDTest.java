package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_28_SBDTest {

    @Test
    public void testGetProperty() throws Exception {
        // Mock the Context that will be delegated to when a key is not in the local map
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("c")).thenReturn("contextValue");

        // Create the ModelInterpretationContext instance.
        // The constructor used in Logback is (Context, Model, PropertyContainer)
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, null, null);

        // Insert a property directly into the private propertiesMap via reflection
        Field mapField = ModelInterpretationContext.class.getDeclaredField("propertiesMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> propertiesMap = (Map<String, String>) mapField.get(mic);
        propertiesMap.put("a", "valueA");

        // 1. Key present in the local map → should return the local value
        assertEquals("valueA", mic.getProperty("a"));

        // 2. Key absent from the local map → should delegate to the Context
        assertEquals("contextValue", mic.getProperty("c"));

        // 3. Key absent from both → should return null
        assertNull(mic.getProperty("missing"));
    }
}
