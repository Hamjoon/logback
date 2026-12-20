package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getProperty(String)}.
 *
 * The method should first look into the internal {@code propertiesMap}. If the key is not
 * present there it must delegate to the supplied {@link Context}.
 */
public class ModelInterpretationContext_getProperty_28_SDTest {

    @Test
    public void testGetProperty() {
        // --------------------------------------------------------------------
        // Arrange – a mock Context that returns a known value for a given key
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("contextKey")).thenReturn("contextValue");

        // ModelInterpretationContext expects a Context, a Model and a PropertyContainer.
        // Context itself implements PropertyContainer, so we can reuse the mock for both.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, (Model) null, mockContext);

        // --------------------------------------------------------------------
        // Act – put a property directly into the internal map
        // --------------------------------------------------------------------
        mic.addProperty("localKey", "localValue");

        // --------------------------------------------------------------------
        // Assert – the value is retrieved from the internal map
        // --------------------------------------------------------------------
        assertEquals("localValue", mic.getProperty("localKey"));

        // --------------------------------------------------------------------
        // Assert – a key not present in the map is delegated to the Context
        // --------------------------------------------------------------------
        assertEquals("contextValue", mic.getProperty("contextKey"));

        // --------------------------------------------------------------------
        // Assert – an unknown key yields null (neither map nor Context knows it)
        // --------------------------------------------------------------------
        assertNull(mic.getProperty("unknownKey"));
    }
}
