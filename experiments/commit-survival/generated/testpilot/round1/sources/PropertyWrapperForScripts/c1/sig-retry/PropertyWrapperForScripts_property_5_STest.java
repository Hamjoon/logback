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

        // Create the wrapper using the constructor that accepts a PropertyContainer.
        // PropertyWrapperForScripts has a constructor `PropertyWrapperForScripts(PropertyContainer pc)`.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(mockContainer);

        // Act & Assert: verify that the wrapper forwards the call correctly
        assertEquals("value1", wrapper.property("key1"));
        assertNull(wrapper.property("key2"));

        // Verify interaction with the mock
        Mockito.verify(mockContainer).getProperty("key1");
        Mockito.verify(mockContainer).getProperty("key2");
    }
}
