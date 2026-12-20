package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_property_5_SBTest {

    @Test
    public void testProperty() {
        // Arrange: create mock PropertyContainers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Use the no‑arg constructor and inject the containers via the public setters
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setLocalPropertyContainer(local);
        wrapper.setContextPropertyContainer(context);

        // Mock the static OptionHelper.propertyLookup method
        try (MockedStatic<OptionHelper> mocked = Mockito.mockStatic(OptionHelper.class)) {
            // When the key is "myKey" return a non‑null value
            mocked.when(() -> OptionHelper.propertyLookup("myKey", local, context))
                  .thenReturn("value");
            // When the key is "nullKey" return null to trigger the empty‑string fallback
            mocked.when(() -> OptionHelper.propertyLookup("nullKey", local, context))
                  .thenReturn(null);

            // Act & Assert
            assertEquals("value", wrapper.property("myKey"));
            assertEquals("", wrapper.property("nullKey"));
        }
    }
}
