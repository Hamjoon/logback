package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#property(String)}.
 */
public class PropertyWrapperForScripts_property_5_STest {

    @Test
    public void testProperty() {
        // Arrange – create a mock PropertyContainer that returns a known value
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        Mockito.when(mockContainer.getProperty("missingKey")).thenReturn(null);

        // The class under test delegates to the supplied PropertyContainer.
        // It has a no‑arg constructor; the mock is injected via the setter.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainer(mockContainer);   // inject the mock

        // Act – request a property that exists
        String actual = wrapper.property("existingKey");

        // Assert – the value is correctly delegated
        assertEquals("expectedValue", actual);
        Mockito.verify(mockContainer).getProperty("existingKey");

        // Act – request a property that does not exist (null result)
        String missing = wrapper.property("missingKey");

        // Assert – null is propagated unchanged
        assertNull(missing);
        Mockito.verify(mockContainer).getProperty("missingKey");
    }
}
