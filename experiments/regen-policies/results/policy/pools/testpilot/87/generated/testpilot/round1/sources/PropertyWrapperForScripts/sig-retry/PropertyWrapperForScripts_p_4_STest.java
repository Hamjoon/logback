package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyWrapperForScripts#p(String)}.
 */
public class PropertyWrapperForScripts_p_4_STest {

    @Test
    public void testP() throws Exception {
        // Arrange: create a mock PropertyContainer and define its behaviour.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        Mockito.when(mockContainer.getProperty(null)).thenReturn(null);

        // The class under test has a no‑arg constructor.  We inject the mock
        // PropertyContainer via reflection (the field is private in the
        // production code).
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        Field pcField = PropertyWrapperForScripts.class.getDeclaredField("propertyContainer");
        pcField.setAccessible(true);
        pcField.set(wrapper, mockContainer);

        // Act & Assert: normal key resolution.
        assertEquals("expectedValue", wrapper.p("existingKey"));

        // Act & Assert: null key should safely return null.
        assertNull(wrapper.p(null));

        // Verify that the underlying container was consulted exactly as expected.
        Mockito.verify(mockContainer).getProperty("existingKey");
        Mockito.verify(mockContainer).getProperty(null);
    }
}
