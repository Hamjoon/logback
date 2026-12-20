package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#setPropertyContainers(PropertyContainer, PropertyContainer)}.
 *
 * The test verifies that the wrapper correctly stores the supplied containers and
 * that property lookup follows the expected precedence: local container first,
 * then the context container.
 */
public class PropertyWrapperForScripts_setPropertyContainers_1_STest {

    @Test
    public void testSetPropertyContainers() {
        // Arrange: create a wrapper and two mock property containers
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Stub the containers: local knows "key1", context knows "key2"
        Mockito.when(local.getPropertyValue("key1")).thenReturn("localValue");
        Mockito.when(local.getPropertyValue("key2")).thenReturn(null);
        Mockito.when(context.getPropertyValue("key2")).thenReturn("contextValue");
        Mockito.when(context.getPropertyValue("key1")).thenReturn(null);

        // Act: set the containers on the wrapper
        wrapper.setPropertyContainers(local, context);

        // Assert: property lookup respects the precedence order
        assertEquals("localValue", wrapper.getPropertyValue("key1"));
        assertEquals("contextValue", wrapper.getPropertyValue("key2"));

        // Verify that the wrapper consulted the correct containers
        Mockito.verify(local).getPropertyValue("key1");
        Mockito.verify(context, Mockito.never()).getPropertyValue("key1");
        Mockito.verify(local).getPropertyValue("key2");
        Mockito.verify(context).getPropertyValue("key2");
    }
}
