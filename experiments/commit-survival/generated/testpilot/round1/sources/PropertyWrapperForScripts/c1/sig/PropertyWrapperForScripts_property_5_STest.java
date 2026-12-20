package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_property_5_STest {

    @Test
    public void testProperty() throws Exception {
        // Arrange: mock a PropertyContainer that returns a value for one key and null for another
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("key1")).thenReturn("value1");
        Mockito.when(mockContainer.getProperty("key2")).thenReturn(null);

        // Create the wrapper and inject the mock via reflection (the field name in Logback is "propertyContainer")
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        java.lang.reflect.Field pcField = PropertyWrapperForScripts.class.getDeclaredField("propertyContainer");
        pcField.setAccessible(true);
        pcField.set(wrapper, mockContainer);

        // Act & Assert: verify that the wrapper forwards the call correctly
        assertEquals("value1", wrapper.property("key1"));
        assertNull(wrapper.property("key2"));

        // Verify interaction with the mock
        Mockito.verify(mockContainer).getProperty("key1");
        Mockito.verify(mockContainer).getProperty("key2");
    }
}
