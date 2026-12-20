package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_property_5_STest {

    @Test
    public void testProperty() {
        // Arrange – create a mock PropertyContainer that returns a known value for a key
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        Mockito.when(mockContainer.getProperty("missingKey")).thenReturn(null);

        // The class under test delegates to the supplied PropertyContainer
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(mockContainer);

        // Act & Assert – existing key should be returned unchanged
        String actual = wrapper.property("existingKey");
        assertEquals("expectedValue", actual);

        // Act & Assert – missing key should result in null
        assertNull(wrapper.property("missingKey"));

        // Verify that the mock was queried exactly once for each key
        Mockito.verify(mockContainer, Mockito.times(1)).getProperty("existingKey");
        Mockito.verify(mockContainer, Mockito.times(1)).getProperty("missingKey");
    }
}
