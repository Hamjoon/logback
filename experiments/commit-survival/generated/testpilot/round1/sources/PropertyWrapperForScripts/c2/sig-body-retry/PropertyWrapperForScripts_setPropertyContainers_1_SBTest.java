package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyWrapperForScripts_setPropertyContainers_1_SBTest {

    @Test
    public void testSetPropertyContainers() {
        // Arrange – create mocks for the two PropertyContainer arguments
        PropertyContainer localContainer = mock(PropertyContainer.class);
        PropertyContainer contextContainer = mock(PropertyContainer.class);

        // Stub behaviour: local container knows only "localKey"
        when(localContainer.getProperty("localKey")).thenReturn("localValue");
        // Context container knows only "contextKey"
        when(contextContainer.getProperty("contextKey")).thenReturn("contextValue");
        // Neither knows "missingKey" – local returns null, context returns a fallback
        when(localContainer.getProperty("missingKey")).thenReturn(null);
        when(contextContainer.getProperty("missingKey")).thenReturn("fallbackValue");

        // Act – create the wrapper and inject the containers
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(localContainer, contextContainer);

        // Assert – values are resolved from the appropriate container
        assertEquals("localValue", ((PropertyContainer) wrapper).getProperty("localKey"));
        assertEquals("contextValue", ((PropertyContainer) wrapper).getProperty("contextKey"));
        // When the local container returns null, the wrapper should fall back to the context container
        assertEquals("fallbackValue", ((PropertyContainer) wrapper).getProperty("missingKey"));

        // Verify that the wrapper consulted the containers in the expected order
        verify(localContainer).getProperty("localKey");
        verify(contextContainer, never()).getProperty("localKey");

        verify(localContainer).getProperty("contextKey");
        verify(contextContainer).getProperty("contextKey");

        verify(localContainer).getProperty("missingKey");
        verify(contextContainer).getProperty("missingKey");
    }
}
