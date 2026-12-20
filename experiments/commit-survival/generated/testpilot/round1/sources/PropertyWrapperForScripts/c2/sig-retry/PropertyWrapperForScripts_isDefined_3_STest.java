package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 */
public class PropertyWrapperForScripts_isDefined_3_STest {

    @Test
    public void testIsDefined() throws Exception {
        // Arrange: create a mock PropertyContainer that returns a value for one key
        // and null for another key.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("presentKey")).thenReturn("someValue");
        Mockito.when(mockContainer.getProperty("absentKey")).thenReturn(null);

        // The class under test has only a no‑arg constructor.  We inject the mock
        // container via reflection (the field name in the current Logback version
        // is "propertyContainer").
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        Field pcField = PropertyWrapperForScripts.class.getDeclaredField("propertyContainer");
        pcField.setAccessible(true);
        pcField.set(wrapper, mockContainer);

        // Act & Assert: the wrapper should report the key with a non‑null value as defined.
        assertTrue("Key with a value should be reported as defined",
                wrapper.isDefined("presentKey"));

        // Act & Assert: the wrapper should report the key with a null value as not defined.
        assertFalse("Key with a null value should be reported as not defined",
                wrapper.isDefined("absentKey"));
    }
}
