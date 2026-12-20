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
        // Arrange: create a mock PropertyContainer that knows about "myVar"
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("myVar")).thenReturn("value");

        // Act: substitute variables in the input string
        String input = "Hello ${myVar}!";
        String actual = OptionHelper.substVars(input, pc);

        // Assert: the placeholder is replaced with the value from the PropertyContainer
        assertEquals("Hello value!", actual);
    }
}
