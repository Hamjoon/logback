package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer)}.
 */
public class OptionHelper_substVars_5_SBTest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange: mock a PropertyContainer that knows about "name" but not "missing"
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("name")).thenReturn("World");
        Mockito.when(pc.getProperty("missing")).thenReturn(null); // not set

        // Input string contains a normal variable and a variable with a default value
        String input = "Hello ${name}! Value is ${missing:-default}.";
        String expected = "Hello World! Value is default.";

        // Act
        String actual = OptionHelper.substVars(input, pc);

        // Assert
        assertEquals(expected, actual);
    }
}
