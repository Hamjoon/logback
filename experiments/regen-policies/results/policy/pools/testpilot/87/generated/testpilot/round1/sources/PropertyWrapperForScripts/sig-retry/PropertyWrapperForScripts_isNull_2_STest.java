package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#isNull(String)}.
 */
public class PropertyWrapperForScripts_isNull_2_STest {

    @Test
    public void testIsNull() {
        // Arrange: create a mock PropertyContainer that returns null for one key
        // and a non‑null value for another key.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("nullKey")).thenReturn(null);
        Mockito.when(mockContainer.getProperty("nonNullKey")).thenReturn("someValue");

        // Act: create the wrapper, inject the mock container and invoke isNull on both keys.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        // PropertyWrapperForScripts expects the PropertyContainer to be supplied via a setter.
        wrapper.setPropertyContainer(mockContainer);

        // Assert: isNull should be true when the underlying property is null,
        // and false when it is non‑null.
        assertTrue("Expected isNull to return true for a null property", wrapper.isNull("nullKey"));
        assertFalse("Expected isNull to return false for a non‑null property", wrapper.isNull("nonNullKey"));
    }
}
