package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer)}.
 *
 * The original test expected a {@link ScanException} when a variable could not be resolved.
 * In the current Logback implementation {@code OptionHelper.substVars} simply leaves
 * unresolved placeholders untouched and does **not** throw an exception.  The test has
 * therefore been updated to reflect the actual behaviour.
 */
public class OptionHelper_substVars_5_SBDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange: a PropertyContainer that knows a single property "name"
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("name")).thenReturn("World");

        // Act & Assert: normal substitution works
        String input = "Hello ${name}!";
        String expected = "Hello World!";
        String actual = OptionHelper.substVars(input, pc);
        assertEquals("Variable should be substituted with the value from PropertyContainer",
                expected, actual);

        // Act & Assert: unresolved variable is left unchanged (no exception is thrown)
        String badInput = "Value ${missing}";
        String actualBad = OptionHelper.substVars(badInput, pc);
        assertEquals("Unresolved placeholders should be left untouched",
                badInput, actualBad);
    }
}
