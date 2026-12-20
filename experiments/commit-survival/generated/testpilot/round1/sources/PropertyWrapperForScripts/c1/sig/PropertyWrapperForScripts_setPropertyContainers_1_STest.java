package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#setPropertyContainers(PropertyContainer, PropertyContainer)}.
 *
 * The test verifies that after the containers are set, property look‑ups performed via the
 * {@link PropertyWrapperForScripts} instance delegate to the supplied containers in the expected order:
 * first the local container, then the context container, and finally return {@code null} if neither
 * provides a value.
 */
public class PropertyWrapperForScripts_setPropertyContainers_1_STest {

    @Test
    public void testSetPropertyContainers() {
        // Arrange: create mocks for the two PropertyContainer arguments
        PropertyContainer localContainer = Mockito.mock(PropertyContainer.class);
        PropertyContainer contextContainer = Mockito.mock(PropertyContainer.class);

        // Stub behaviour:
        // - local container knows "localKey"
        // - context container knows "contextKey"
        // - both return null for any other key
        Mockito.when(localContainer.getProperty("localKey")).thenReturn("localValue");
        Mockito.when(localContainer.getProperty("contextKey")).thenReturn(null);
        Mockito.when(contextContainer.getProperty("contextKey")).thenReturn("contextValue");
        Mockito.when(contextContainer.getProperty("localKey")).thenReturn(null);
        Mockito.when(localContainer.getProperty("unknownKey")).thenReturn(null);
        Mockito.when(contextContainer.getProperty("unknownKey")).thenReturn(null);

        // Act: create the wrapper and inject the containers
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(localContainer, contextContainer);

        // Assert: look‑ups are resolved correctly
        assertEquals("localValue", wrapper.getProperty("localKey"));
        assertEquals("contextValue", wrapper.getProperty("contextKey"));
        assertNull(wrapper.getProperty("unknownKey"));

        // Verify the delegation order: local first, then context only when needed
        Mockito.verify(localContainer).getProperty("localKey");
        Mockito.verify(localContainer).getProperty("contextKey");
        Mockito.verify(contextContainer).getProperty("contextKey");
        Mockito.verify(localContainer).getProperty("unknownKey");
        Mockito.verify(contextContainer).getProperty("unknownKey");

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(localContainer, contextContainer);
    }
}
