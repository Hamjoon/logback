package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 */
public class PropertyWrapperForScripts_isDefined_3_STest {

    @Test
    public void testIsDefined() throws Exception {
        // Arrange: create a mock PropertyContainer that returns a value for one key
        // and null for another key.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("definedKey")).thenReturn("someValue");
        Mockito.when(mockContainer.getProperty("undefinedKey")).thenReturn(null);

        // PropertyWrapperForScripts has a no‑arg constructor.  We need to inject the
        // mock PropertyContainer so that the wrapper delegates to it.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // First try a public setter (if the class provides one).  If it does not exist,
        // fall back to setting the private field via reflection.
        try {
            wrapper.getClass()
                   .getMethod("setPropertyContainer", PropertyContainer.class)
                   .invoke(wrapper, mockContainer);
        } catch (NoSuchMethodException e) {
            // No public setter – access the private field directly.
            java.lang.reflect.Field field = wrapper.getClass()
                                                   .getDeclaredField("propertyContainer");
            field.setAccessible(true);
            field.set(wrapper, mockContainer);
        }

        // Act & Assert: the wrapper should report a non‑null value as defined
        // and a null value as not defined.
        assertTrue("Key with a value should be reported as defined",
                wrapper.isDefined("definedKey"));
        assertFalse("Key with a null value should be reported as not defined",
                wrapper.isDefined("undefinedKey"));
    }
}
