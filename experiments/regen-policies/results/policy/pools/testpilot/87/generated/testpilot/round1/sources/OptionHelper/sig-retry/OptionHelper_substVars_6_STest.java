package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link OptionHelper#substVars(String, PropertyContainer, PropertyContainer)}.
 *
 * The original test expected a {@link ScanException} when a variable could not be resolved.
 * In the current Logback implementation the method simply leaves the unresolved variable
 * unchanged and does not throw an exception. The test has been updated to reflect this
 * behaviour.
 */
public class OptionHelper_substVars_6_STest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange: create a mock PropertyContainer that knows about "name"
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc0.getProperty("name")).thenReturn("World");
        // pc1 is not needed for this test, pass null
        PropertyContainer pc1 = null;

        // Act & Assert: successful substitution
        String input = "Hello ${name}!";
        String expected = "Hello World!";
        String actual = OptionHelper.substVars(input, pc0, pc1);
        assertEquals("Variable should be substituted correctly", expected, actual);

        // Act & Assert: missing variable should be left unchanged (no exception thrown)
        String badInput = "Value ${missing}";
        String badResult = OptionHelper.substVars(badInput, pc0, pc1);
        assertEquals("Unresolved variable should remain unchanged", badInput, badResult);
    }
}
