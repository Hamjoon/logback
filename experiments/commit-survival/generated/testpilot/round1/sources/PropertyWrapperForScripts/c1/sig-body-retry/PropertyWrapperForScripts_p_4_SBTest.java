package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_p_4_SBTest {

    @Test
    public void testP() throws Exception {
        // Arrange: create a mock PropertyContainer and define its behaviour
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        Mockito.when(mockContainer.getProperty("missingKey")).thenReturn(null);

        // The class under test
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // PropertyWrapper (the superclass) holds the container in a private field.
        // Use reflection to inject the mock container.
        Field containerField = PropertyWrapper.class.getDeclaredField("propertyContainer");
        containerField.setAccessible(true);
        containerField.set(wrapper, mockContainer);

        // Act & Assert: existing key should return the mapped value
        assertEquals("expectedValue", wrapper.p("existingKey"));

        // Act & Assert: missing key should return null
        assertNull(wrapper.p("missingKey"));

        // Verify that the mock was consulted for both keys
        Mockito.verify(mockContainer).getProperty("existingKey");
        Mockito.verify(mockContainer).getProperty("missingKey");
    }
}
