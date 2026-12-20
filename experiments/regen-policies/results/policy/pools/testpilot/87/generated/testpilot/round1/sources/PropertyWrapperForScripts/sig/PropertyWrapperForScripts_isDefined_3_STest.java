package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 *
 * The test creates a {@link PropertyWrapperForScripts} instance whose
 * internal {@link PropertyContainer} is a Mockito mock. The mock is
 * configured to return a non‑null value for a known key and {@code null}
 * for an unknown key. The test then verifies that {@code isDefined}
 * reports the correct result for both cases.
 */
public class PropertyWrapperForScripts_isDefined_3_STest {

    @Test
    public void testIsDefined() throws Exception {
        // Arrange: mock a PropertyContainer
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("knownKey")).thenReturn("someValue");
        Mockito.when(mockContainer.getProperty("unknownKey")).thenReturn(null);

        // Create the wrapper and inject the mock via reflection
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        Field pcField = PropertyWrapperForScripts.class.getDeclaredField("propertyContainer");
        pcField.setAccessible(true);
        pcField.set(wrapper, mockContainer);

        // Act & Assert: known key should be reported as defined
        assertTrue("The key 'knownKey' should be defined", wrapper.isDefined("knownKey"));

        // Act & Assert: unknown key should be reported as not defined
        assertFalse("The key 'unknownKey' should NOT be defined", wrapper.isDefined("unknownKey"));
    }
}
