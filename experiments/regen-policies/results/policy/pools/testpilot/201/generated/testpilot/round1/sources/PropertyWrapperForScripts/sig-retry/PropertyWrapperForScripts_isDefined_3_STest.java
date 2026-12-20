package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 *
 * The test creates a mock {@link PropertyContainer}, configures it to return
 * a non‑null value for a known key and {@code null} for an unknown key, and
 * verifies that {@code isDefined} reports the correct result.
 *
 * The original test failed because {@link PropertyWrapperForScripts} only
 * provides a no‑arg constructor.  The test now creates an instance using the
 * default constructor and injects the mock {@link PropertyContainer} via
 * reflection (the field name is {@code propertyContainer} in the current
 * Logback implementation).  This keeps the test independent of any
 * potential setter method that might be added in the future.
 */
public class PropertyWrapperForScripts_isDefined_3_STest {

    @Test
    public void testIsDefined() throws Exception {
        // Arrange: mock a PropertyContainer
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("definedKey")).thenReturn("someValue");
        Mockito.when(mockContainer.getProperty("undefinedKey")).thenReturn(null);

        // The class under test wraps the mocked container.
        // It only has a no‑arg constructor, so we inject the mock via reflection.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // The field name used by Logback is "propertyContainer".
        Field pcField = PropertyWrapperForScripts.class.getDeclaredField("propertyContainer");
        pcField.setAccessible(true);
        pcField.set(wrapper, mockContainer);

        // Act & Assert: a key with a non‑null value is considered defined
        assertTrue("Key 'definedKey' should be reported as defined",
                wrapper.isDefined("definedKey"));

        // Act & Assert: a key with a null value is not defined
        assertFalse("Key 'undefinedKey' should be reported as not defined",
                wrapper.isDefined("undefinedKey"));

        // Act & Assert: a null argument should safely return false
        assertFalse("Null key should be reported as not defined",
                wrapper.isDefined(null));
    }
}
