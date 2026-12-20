package ch.qos.logback.core.joran.conditional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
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
        // Arrange: create a mock PropertyContainer that returns a known value for a given key
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        Mockito.when(mockContainer.getProperty("missingKey")).thenReturn(null);

        // The class under test expects a PropertyContainer in its constructor
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(mockContainer);

        // Act & Assert: existing key should return the value supplied by the mock
        String actual = wrapper.property("existingKey");
        assertEquals("expectedValue", actual);

        // Act & Assert: a missing key should result in null (no value found)
        assertNull(wrapper.property("missingKey"));
    }
}
