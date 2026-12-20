package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#isNull(String)}.
 */
public class PropertyWrapperForScripts_isNull_2_SBTest {

    @Test
    public void testIsNull() {
        // Mock the two PropertyContainer collaborators.
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Define lookup behaviour:
        // - keyInLocal is found only in the local container.
        // - keyInContext is found only in the context container.
        // - keyMissing is absent from both containers.
        Mockito.when(local.getProperty("keyInLocal")).thenReturn("localValue");
        Mockito.when(local.getProperty("keyInContext")).thenReturn(null);
        Mockito.when(local.getProperty("keyMissing")).thenReturn(null);

        Mockito.when(context.getProperty("keyInLocal")).thenReturn(null);
        Mockito.when(context.getProperty("keyInContext")).thenReturn("contextValue");
        Mockito.when(context.getProperty("keyMissing")).thenReturn(null);

        // Create the wrapper under test using the no‑arg constructor.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // Inject the mocked containers.  PropertyWrapper (the superclass) provides
        // the setters for the local and context containers.
        wrapper.setLocal(local);
        wrapper.setContext(context);

        // The key is present in the local container → isNull should be false.
        assertFalse("keyInLocal should not be considered null", wrapper.isNull("keyInLocal"));

        // The key is present in the context container → isNull should be false.
        assertFalse("keyInContext should not be considered null", wrapper.isNull("keyInContext"));

        // The key is absent from both containers → isNull should be true.
        assertTrue("keyMissing should be considered null", wrapper.isNull("keyMissing"));
    }
}
