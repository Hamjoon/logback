package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 *
 * The test creates a {@link PropertyWrapperForScripts} instance whose
 * internal {@link PropertyContainer} is a Mockito mock. The mock is
 * configured to return a non‑null value for a known key and {@code null}
 * for an unknown key. The test then verifies that {@code isDefined}
 * reports the correct result for both cases.
 *
 * The original test failed because the field {@code propertyContainer}
 * is declared in the superclass of {@link PropertyWrapperForScripts},
 * not directly in the class itself. The fix obtains the field from the
 * appropriate class in the hierarchy.
 */
public class PropertyWrapperForScripts_isDefined_3_STest {

    @Test
    public void testIsDefined() throws Exception {
        // Arrange: mock a PropertyContainer
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("knownKey")).thenReturn("someValue");
        Mockito.when(mockContainer.getProperty("unknownKey")).thenReturn(null);

        // Create the wrapper and inject the mock via reflection.
        // The field "propertyContainer" lives in the superclass (PropertyWrapper),
        // so we have to look it up there.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        Class<?> clazz = PropertyWrapperForScripts.class;
        Field pcField = null;
        while (clazz != null) {
            try {
                pcField = clazz.getDeclaredField("propertyContainer");
                break; // found it
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass(); // continue up the hierarchy
            }
        }
        if (pcField == null) {
            throw new NoSuchFieldException("Field 'propertyContainer' not found in class hierarchy.");
        }

        pcField.setAccessible(true);
        pcField.set(wrapper, mockContainer);

        // Act & Assert: known key should be reported as defined
        assertTrue("The key 'knownKey' should be defined", wrapper.isDefined("knownKey"));

        // Act & Assert: unknown key should be reported as not defined
        assertFalse("The key 'unknownKey' should NOT be defined", wrapper.isDefined("unknownKey"));
    }
}
