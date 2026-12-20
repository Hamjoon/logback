package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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

        // Act & Assert: missing variable should cause ScanException
        String badInput = "Value ${missing}";
        try {
            OptionHelper.substVars(badInput, pc0, pc1);
            fail("Expected ScanException for undefined variable");
        } catch (ScanException e) {
            // Verify that the exception message mentions the missing variable
            assertTrue("Exception message should contain the missing variable name",
                    e.getMessage().contains("missing"));
        }
    }
}
