package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#getProperty(String)}.
 */
public class ModelInterpretationContext_getProperty_27_STest {

    /**
     * Helper that injects a local property into a {@link ModelInterpretationContext}
     * using reflection, because the class does not expose a public setter for
     * properties.
     */
    private static void injectLocalProperty(ModelInterpretationContext mic,
                                            String key,
                                            String value) throws Exception {
        // The internal map that stores local properties is named either
        // "propertyMap" or "properties" in different Logback versions.
        Field mapField;
        try {
            mapField = ModelInterpretationContext.class.getDeclaredField("propertyMap");
        } catch (NoSuchFieldException e) {
            mapField = ModelInterpretationContext.class.getDeclaredField("properties");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) mapField.get(mic);
        map.put(key, value);
    }

    @Test
    public void testGetProperty() throws Exception {
        // Mock a Context that returns a known value for a given key
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the interpretation context with the mocked Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Inject a property directly into the ModelInterpretationContext
        injectLocalProperty(mic, "localKey", "localValue");

        // 1. Property defined locally should be returned
        assertEquals("localValue", mic.getProperty("localKey"));

        // 2. Property not defined locally but present in the underlying Context should be returned
        assertEquals("ctxValue", mic.getProperty("ctxKey"));

        // 3. Unknown property should return null
        assertNull(mic.getProperty("unknownKey"));
    }
}
