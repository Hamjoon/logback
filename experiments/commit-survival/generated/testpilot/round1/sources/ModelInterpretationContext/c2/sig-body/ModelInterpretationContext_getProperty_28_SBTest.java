package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class ModelInterpretationContext_getProperty_28_SBTest {

    @Test
    public void testGetProperty() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the collaborators required by the constructor
        Context mockContext = mock(Context.class);
        Model mockModel = mock(Model.class);
        DefaultNestedComponentRegistry mockRegistry = mock(DefaultNestedComponentRegistry.class);
        BeanDescriptionCache mockCache = mock(BeanDescriptionCache.class);

        // Stub the context to return a value for a key that is *not* in the local map
        when(mockContext.getProperty("fallbackKey")).thenReturn("fallbackValue");

        // Create the instance under test
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext, mockModel, mockRegistry, mockCache);

        // Use reflection to inject a property directly into the private map
        Field mapField = ModelInterpretationContext.class.getDeclaredField("propertiesMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> props = (Map<String, String>) mapField.get(mic);
        props.put("localKey", "localValue");

        // ----- act -----------------------------------------------------------
        String valueFromLocal = mic.getProperty("localKey");       // should come from the map
        String valueFromContext = mic.getProperty("fallbackKey"); // should delegate to context

        // ----- assert ---------------------------------------------------------
        assertEquals("localValue", valueFromLocal);
        assertEquals("fallbackValue", valueFromContext);

        // Verify that the context was *not* consulted for the local key
        verify(mockContext, never()).getProperty("localKey");
        // Verify that the context was consulted exactly once for the fallback key
        verify(mockContext, times(1)).getProperty("fallbackKey");
        // No other interactions with the context
        verifyNoMoreInteractions(mockContext);
    }
}
