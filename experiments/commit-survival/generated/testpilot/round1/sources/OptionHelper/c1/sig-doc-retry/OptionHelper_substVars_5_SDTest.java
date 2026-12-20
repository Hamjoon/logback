package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_substVars_5_SDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange: mock a PropertyContainer that supplies values for some variables
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("var1")).thenReturn("value1");
        // var2 is deliberately left undefined to trigger default handling
        Mockito.when(pc.getProperty("var2")).thenReturn(null);
        // var3 is also undefined and has no default – OptionHelper leaves the placeholder unchanged
        Mockito.when(pc.getProperty("var3")).thenReturn(null);

        // Act & Assert: substitute variables that have values and defaults
        String inputWithDefaults = "prefix-${var1}-${var2:-defaultValue}-suffix";
        String substituted = OptionHelper.substVars(inputWithDefaults, pc);
        assertEquals("prefix-value1-defaultValue-suffix", substituted);

        // Act & Assert: a missing variable without a default is left unchanged
        String inputMissing = "bad-${var3}";
        String result = OptionHelper.substVars(inputMissing, pc);
        assertEquals("bad-${var3}", result);
    }
}
