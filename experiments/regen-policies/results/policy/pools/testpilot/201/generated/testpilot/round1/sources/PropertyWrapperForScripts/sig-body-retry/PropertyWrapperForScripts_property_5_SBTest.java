package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#property(String)}.
 */
public class PropertyWrapperForScripts_property_5_SBTest {

    @Test
    public void testProperty() {
        // Arrange: create mocks for the local and context PropertyContainers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // The class under test – use the no‑arg constructor and inject the containers
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setLocalPropertyContainer(local);
        wrapper.setContextPropertyContainer(context);

        // Mock the static OptionHelper.propertyLookup method
        try (MockedStatic<OptionHelper> mockedOptionHelper = Mockito.mockStatic(OptionHelper.class)) {
            // When the key exists, return a non‑null value
            mockedOptionHelper.when(() -> OptionHelper.propertyLookup("existingKey", local, context))
                              .thenReturn("foundValue");

            // When the key does not exist, return null
            mockedOptionHelper.when(() -> OptionHelper.propertyLookup("missingKey", local, context))
                              .thenReturn(null);

            // Act & Assert: existing key should return the value from OptionHelper
            assertEquals("foundValue", wrapper.property("existingKey"));

            // Act & Assert: missing key should result in an empty string
            assertEquals("", wrapper.property("missingKey"));
        }
    }
}
