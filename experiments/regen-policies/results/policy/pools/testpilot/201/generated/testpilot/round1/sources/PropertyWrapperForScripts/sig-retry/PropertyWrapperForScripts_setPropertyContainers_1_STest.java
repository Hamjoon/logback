package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#setPropertyContainers(PropertyContainer, PropertyContainer)}.
 *
 * The test verifies that the wrapper correctly delegates property look‑ups to the
 * supplied local and context {@link PropertyContainer}s and that the local container
 * takes precedence over the context container when the same key exists in both.
 */
public class PropertyWrapperForScripts_setPropertyContainers_1_STest {

    @Test
    public void testSetPropertyContainers() {
        // Arrange – create mock containers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Define behaviour for the mocks
        Mockito.when(local.getProperty("localKey")).thenReturn("localValue");
        Mockito.when(context.getProperty("contextKey")).thenReturn("contextValue");

        // Same key in both containers – local should win
        Mockito.when(local.getProperty("commonKey")).thenReturn("localCommon");
        Mockito.when(context.getProperty("commonKey")).thenReturn("contextCommon");

        // No value for an unknown key
        Mockito.when(local.getProperty("unknownKey")).thenReturn(null);
        Mockito.when(context.getProperty("unknownKey")).thenReturn(null);

        // Act – set the containers on the wrapper
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);

        // Assert – values are resolved from the correct container
        assertEquals("localValue", ((PropertyContainer) wrapper).getProperty("localKey"));
        assertEquals("contextValue", ((PropertyContainer) wrapper).getProperty("contextKey"));

        // Local container has precedence over context container
        assertEquals("localCommon", ((PropertyContainer) wrapper).getProperty("commonKey"));

        // Unknown key yields null (neither container supplies a value)
        assertNull(((PropertyContainer) wrapper).getProperty("unknownKey"));
    }
}
