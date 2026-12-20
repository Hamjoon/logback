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
        // Arrange: create two mock PropertyContainers
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 provides var1, pc1 provides var2, neither provides var3 (to trigger default)
        Mockito.when(pc0.getProperty("var1")).thenReturn("value1");
        Mockito.when(pc0.getProperty("var3")).thenReturn(null);
        Mockito.when(pc1.getProperty("var2")).thenReturn("value2");
        Mockito.when(pc1.getProperty("var3")).thenReturn(null);

        // Input string contains three placeholders:
        //   ${var1}  -> resolved from pc0
        //   ${var2}  -> resolved from pc1
        //   ${var3:-defaultValue} -> not found, should use default
        String input = "prefix-${var1}-${var2}-${var3:-defaultValue}-suffix";

        // Act: perform substitution
        String result = OptionHelper.substVars(input, pc0, pc1);

        // Assert: all placeholders are correctly replaced
        String expected = "prefix-value1-value2-defaultValue-suffix";
        assertEquals("Variable substitution did not produce the expected result", expected, result);

        // Verify that the mocks were queried as expected
        Mockito.verify(pc0).getProperty("var1");
        Mockito.verify(pc0).getProperty("var3");
        Mockito.verify(pc1).getProperty("var2");
        Mockito.verify(pc1).getProperty("var3");
    }
}
