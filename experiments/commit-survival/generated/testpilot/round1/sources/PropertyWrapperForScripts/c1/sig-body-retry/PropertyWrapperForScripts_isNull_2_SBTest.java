package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link PropertyWrapperForScripts#isNull(String)}.
 *
 * The original test tried to use a non‑existent constructor
 * {@code new PropertyWrapperForScripts(local, context)}.  The
 * {@code PropertyWrapperForScripts} class only provides a no‑arg
 * constructor, so we instantiate it with the default constructor and
 * inject the mocked {@link PropertyContainer}s via reflection.
 */
public class PropertyWrapperForScripts_isNull_2_SBTest {

    @Test
    public void testIsNull() throws Exception {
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

        // Create the wrapper under test using the no‑arg constructor
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // Inject the mocked containers via reflection (the fields are private in the
        // production code)
        Field localField = PropertyWrapperForScripts.class.getDeclaredField("localPropertyContainer");
        localField.setAccessible(true);
        localField.set(wrapper, local);

        Field contextField = PropertyWrapperForScripts.class.getDeclaredField("contextPropertyContainer");
        contextField.setAccessible(true);
        contextField.set(wrapper, context);

        // Act & Assert: isNull should return false for an existing property
        assertFalse("Property should be reported as non‑null", wrapper.isNull(existingKey));

        // Act & Assert: isNull should return true for a missing property
        assertTrue("Property should be reported as null", wrapper.isNull(missingKey));
    }
}
