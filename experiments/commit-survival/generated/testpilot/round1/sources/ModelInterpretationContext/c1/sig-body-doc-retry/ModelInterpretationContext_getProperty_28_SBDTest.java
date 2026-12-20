package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getProperty(String)}.
 *
 * The method should first look up the key in the internal {@code propertiesMap}.
 * If the key is not present, it must delegate to the underlying {@link Context}.
 */
public class ModelInterpretationContext_getProperty_28_SBDTest {

    @Test
    public void testGetProperty() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that will be used as the fallback source.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("fallbackKey")).thenReturn("fallbackValue");

        // Create the ModelInterpretationContext with the mocked Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Populate the internal properties map with a known entry.
        // The public API for adding a property is {@code addSubstitutionProperty}.
        mic.addSubstitutionProperty("localKey", "localValue");

        // ----- act & assert ---------------------------------------------------
        // 1. The key exists in the internal map → should return the local value.
        assertEquals("localValue", mic.getProperty("localKey"));

        // 2. The key does NOT exist in the internal map → should delegate to Context.
        assertEquals("fallbackValue", mic.getProperty("fallbackKey"));

        // Verify that the Context's getProperty was indeed called for the missing key.
        Mockito.verify(mockContext, Mockito.times(1)).getProperty("fallbackKey");
    }
}
