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
    public void testSubstVars() throws Exception {
        // Arrange: a PropertyContainer that knows a single property "name"
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("name")).thenReturn("World");

        // Act & Assert: normal substitution works
        String input = "Hello ${name}!";
        String expected = "Hello World!";
        String actual = OptionHelper.substVars(input, pc);
        assertEquals("Variable should be substituted with the value from PropertyContainer", expected, actual);

        // Act & Assert: unresolved variable causes a ScanException
        String badInput = "Value ${missing}";
        try {
            OptionHelper.substVars(badInput, pc);
            fail("Expected ScanException for an unresolved variable");
        } catch (ScanException e) {
            // expected path – verify the message contains the missing variable name
            assertTrue("Exception message should mention the missing variable",
                    e.getMessage().contains("missing"));
        }
    }
}
