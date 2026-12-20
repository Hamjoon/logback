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
    public void testProperty() throws Exception {
        // Arrange: create a mock PropertyContainer that returns a known value for a given key
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        Mockito.when(mockContainer.getProperty("missingKey")).thenReturn(null);

        // The class under test has a no‑arg constructor.  We inject the mock via reflection.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // The field that holds the PropertyContainer is named "propertyContainer" in the
        // implementation (it is declared in the superclass).  We make it accessible and set it.
        java.lang.reflect.Field field = PropertyWrapperForScripts.class
                .getSuperclass()               // PropertyWrapper (the direct superclass)
                .getDeclaredField("propertyContainer");
        field.setAccessible(true);
        field.set(wrapper, mockContainer);

        // Act & Assert: existing key should return the value supplied by the mock
        String actual = wrapper.property("existingKey");
        assertEquals("expectedValue", actual);

        // Act & Assert: a missing key should result in null (no value found)
        assertNull(wrapper.property("missingKey"));
    }
}
