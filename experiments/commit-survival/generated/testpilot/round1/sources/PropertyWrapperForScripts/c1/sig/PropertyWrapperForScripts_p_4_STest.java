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
        // Arrange: create a mock PropertyContainer
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("existingValue");
        Mockito.when(mockContainer.getProperty("nullKey")).thenReturn(null);

        // Create the wrapper instance and inject the mock via reflection
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        Field pcField = PropertyWrapperForScripts.class.getDeclaredField("propertyContainer");
        pcField.setAccessible(true);
        pcField.set(wrapper, mockContainer);

        // Act & Assert: existing key should return the delegated value
        String resultExisting = wrapper.p("existingKey");
        assertEquals("existingValue", resultExisting);

        // Act & Assert: missing key should return null (no NPE)
        String resultMissing = wrapper.p("nullKey");
        assertNull(resultMissing);
    }
}
