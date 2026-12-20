package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_substVars_6_SDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Mock two PropertyContainers
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // Define properties in each container
        Mockito.when(pc0.getProperty("var1")).thenReturn("value1");
        Mockito.when(pc1.getProperty("var2")).thenReturn("value2");
        // Same key in both containers – pc0 should win (higher precedence)
        Mockito.when(pc0.getProperty("common")).thenReturn("pc0");
        Mockito.when(pc1.getProperty("common")).thenReturn("pc1");

        // Input string exercising normal substitution, precedence and default value
        String input = "${var1}-${var2}-${common}-${missing:-default}";
        String expected = "value1-value2-pc0-default";

        String actual = OptionHelper.substVars(input, pc0, pc1);
        assertEquals(expected, actual);

        // Verify that a missing variable without a default triggers ScanException
        try {
            OptionHelper.substVars("${missing}", pc0, pc1);
            fail("Expected ScanException for undefined variable without default");
        } catch (ScanException e) {
            // Expected path – nothing to do
        }
    }
}
