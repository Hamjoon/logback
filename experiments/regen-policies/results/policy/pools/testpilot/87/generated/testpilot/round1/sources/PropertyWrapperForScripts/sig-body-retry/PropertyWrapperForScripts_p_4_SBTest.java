package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_p_4_SBTest {

    @Test
    public void testP() throws Exception {
        // Arrange: create a mock PropertyContainer that returns a known value for a given key
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        Mockito.when(mockContainer.getProperty("missingKey")).thenReturn(null);

        // The PropertyWrapperForScripts instance under test
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // Inject the mock PropertyContainer via reflection (the field is package‑private / private)
        Field containerField = PropertyWrapperForScripts.class.getDeclaredField("propertyContainer");
        containerField.setAccessible(true);
        containerField.set(wrapper, mockContainer);

        // Act & Assert: verify that p(String) delegates to the underlying PropertyContainer
        assertEquals("expectedValue", wrapper.p("existingKey"));
        assertNull("When the underlying container returns null, p should also return null",
                wrapper.p("missingKey"));
    }
}
