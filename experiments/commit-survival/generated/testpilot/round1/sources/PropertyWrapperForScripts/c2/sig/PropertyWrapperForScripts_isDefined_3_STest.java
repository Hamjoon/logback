package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 */
public class PropertyWrapperForScripts_isDefined_3_STest {

    @Test
    public void testIsDefined() {
        // Arrange: create a mock PropertyContainer that returns a value for one key
        // and null for another key.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("presentKey")).thenReturn("someValue");
        Mockito.when(mockContainer.getProperty("absentKey")).thenReturn(null);

        // The class under test wraps the mock container.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(mockContainer);

        // Act & Assert: the wrapper should report the key with a non‑null value as defined.
        assertTrue("Key with a value should be reported as defined", wrapper.isDefined("presentKey"));

        // Act & Assert: the wrapper should report the key with a null value as not defined.
        assertFalse("Key with a null value should be reported as not defined", wrapper.isDefined("absentKey"));
    }
}
