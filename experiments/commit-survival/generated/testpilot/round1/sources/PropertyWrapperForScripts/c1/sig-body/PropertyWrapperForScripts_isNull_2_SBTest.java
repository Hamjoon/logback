package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#isNull(String)}.
 */
public class PropertyWrapperForScripts_isNull_2_SBTest {

    @Test
    public void testIsNull() {
        // Arrange: create mocks for the local and context PropertyContainers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Define behaviour: a key that exists only in the local container
        String existingKey = "existing.key";
        String existingValue = "someValue";
        Mockito.when(local.getProperty(existingKey)).thenReturn(existingValue);
        Mockito.when(context.getProperty(existingKey)).thenReturn(null);

        // Define behaviour: a key that does not exist in either container
        String missingKey = "missing.key";
        Mockito.when(local.getProperty(missingKey)).thenReturn(null);
        Mockito.when(context.getProperty(missingKey)).thenReturn(null);

        // Create the wrapper under test
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(local, context);

        // Act & Assert: isNull should return false for an existing property
        assertFalse("Property should be reported as non‑null", wrapper.isNull(existingKey));

        // Act & Assert: isNull should return true for a missing property
        assertTrue("Property should be reported as null", wrapper.isNull(missingKey));
    }
}
