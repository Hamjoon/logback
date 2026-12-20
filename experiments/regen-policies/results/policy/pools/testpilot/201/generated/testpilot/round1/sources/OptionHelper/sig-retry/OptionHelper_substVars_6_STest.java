package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer, PropertyContainer)}.
 */
public class OptionHelper_substVars_6_STest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange: create two PropertyContainers with overlapping and distinct keys
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 knows "name", pc1 knows "place"
        Mockito.when(pc0.getProperty("name")).thenReturn("Alice");
        Mockito.when(pc0.getProperty("place")).thenReturn(null);
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);

        Mockito.when(pc1.getProperty("place")).thenReturn("Wonderland");
        Mockito.when(pc1.getProperty("name")).thenReturn(null);
        Mockito.when(pc1.getProperty("missing")).thenReturn(null);

        // Input string containing variables that resolve in pc0, pc1 and an unresolved one
        String input = "Hello ${name}, welcome to ${place}! Missing ${missing}.";

        // Act: perform substitution
        String result = OptionHelper.substVars(input, pc0, pc1);

        // Assert: variables are replaced correctly, unresolved variable is replaced with the
        // default undefined marker used by OptionHelper
        String expected = "Hello Alice, welcome to Wonderland! Missing missing_IS_UNDEFINED.";
        assertEquals(expected, result);
    }
}
