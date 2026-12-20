package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer)}.
 */
public class OptionHelper_substVars_5_SBDTest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange: mock a PropertyContainer that knows about "myVar"
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("myVar")).thenReturn("VALUE");

        // Act & Assert: variable is substituted correctly
        String input = "start-${myVar}-end";
        String expected = "start-VALUE-end";
        String actual = OptionHelper.substVars(input, pc);
        assertEquals(expected, actual);

        // Act & Assert: unknown variable is replaced with the placeholder defined by OptionHelper
        // (OptionHelper substitutes undefined variables with "<name>_IS_UNDEFINED")
        String unknownInput = "no-${unknown}-var";
        String unknownExpected = "no-unknown_IS_UNDEFINED-var";
        String unknownActual = OptionHelper.substVars(unknownInput, pc);
        assertEquals(unknownExpected, unknownActual);
    }
}
