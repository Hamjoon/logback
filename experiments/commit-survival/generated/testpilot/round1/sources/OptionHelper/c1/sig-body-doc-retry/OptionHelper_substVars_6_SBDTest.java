package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer, PropertyContainer)}.
 */
public class OptionHelper_substVars_6_SBDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Mock the two PropertyContainer instances
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class); // primary container
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class); // secondary container

        // Define properties in each container
        Mockito.when(pc0.getProperty("name")).thenReturn("World");
        Mockito.when(pc1.getProperty("ctxVar")).thenReturn("Context");

        // 1. Normal substitution using both containers
        String input = "Hello ${name}, from ${ctxVar}";
        String expected = "Hello World, from Context";
        String actual = OptionHelper.substVars(input, pc0, pc1);
        assertEquals(expected, actual);

        // 2. Variable not found in either container should leave the placeholder unchanged
        // (current Logback implementation returns the original string when a variable cannot be resolved)
        String unresolvedInput = "Missing ${undef}";
        String unresolvedResult = OptionHelper.substVars(unresolvedInput, pc0, pc1);
        assertEquals(unresolvedInput, unresolvedResult);

        // 3. Null input should raise IllegalArgumentException
        try {
            OptionHelper.substVars(null, pc0, pc1);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException e) {
            // expected path
        }
    }
}
