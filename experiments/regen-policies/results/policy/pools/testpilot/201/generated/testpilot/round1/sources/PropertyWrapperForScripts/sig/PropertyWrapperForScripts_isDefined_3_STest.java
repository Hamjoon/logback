package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 *
 * The test creates a mock {@link PropertyContainer}, configures it to return
 * a non‑null value for a known key and {@code null} for an unknown key, and
 * verifies that {@code isDefined} reports the correct result.
 */
public class PropertyWrapperForScripts_isDefined_3_STest {

    @Test
    public void testIsDefined() {
        // Arrange: mock a PropertyContainer
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("definedKey")).thenReturn("someValue");
        Mockito.when(mockContainer.getProperty("undefinedKey")).thenReturn(null);
        // The class under test wraps the mocked container
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(mockContainer);

        // Act & Assert: a key with a non‑null value is considered defined
        assertTrue("Key 'definedKey' should be reported as defined", wrapper.isDefined("definedKey"));

        // Act & Assert: a key with a null value is not defined
        assertFalse("Key 'undefinedKey' should be reported as not defined", wrapper.isDefined("undefinedKey"));

        // Act & Assert: a null argument should safely return false
        assertFalse("Null key should be reported as not defined", wrapper.isDefined(null));
    }
}
