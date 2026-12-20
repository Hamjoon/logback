package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#p(String)}.
 */
public class PropertyWrapperForScripts_p_4_STest {

    @Test
    public void testP() {
        // Arrange – create a mock PropertyContainer that returns a known value for a key
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        Mockito.when(mockContainer.getProperty("missingKey")).thenReturn(null);

        // The class under test wraps the PropertyContainer.
        // PropertyWrapperForScripts has a no‑arg constructor; we inject the mock container
        // via the available setter.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainer(mockContainer);   // <-- inject mock

        // Act & Assert – existing key should return the value supplied by the mock
        assertEquals("expectedValue", wrapper.p("existingKey"));

        // Act & Assert – missing key should result in null (the contract of PropertyContainer)
        assertNull(wrapper.p("missingKey"));
    }
}
