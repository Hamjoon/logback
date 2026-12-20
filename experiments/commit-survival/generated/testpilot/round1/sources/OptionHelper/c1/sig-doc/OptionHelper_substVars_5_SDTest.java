package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class OptionHelper_substVars_5_SDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange: mock a PropertyContainer that supplies values for some variables
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("var1")).thenReturn("value1");
        // var2 is deliberately left undefined to trigger default handling
        Mockito.when(pc.getProperty("var2")).thenReturn(null);
        // var3 is also undefined and has no default – this should cause a ScanException
        Mockito.when(pc.getProperty("var3")).thenReturn(null);

        // Act: substitute variables that have values and defaults
        String inputWithDefaults = "prefix-${var1}-${var2:-defaultValue}-suffix";
        String substituted = OptionHelper.substVars(inputWithDefaults, pc);

        // Assert: values and defaults are correctly expanded
        assertEquals("prefix-value1-defaultValue-suffix", substituted);

        // Act & Assert: a missing variable without a default must raise ScanException
        String inputMissing = "bad-${var3}";
        try {
            OptionHelper.substVars(inputMissing, pc);
            fail("Expected ScanException for unresolved variable 'var3'");
        } catch (ScanException e) {
            // Verify that the exception message mentions the missing variable name
            assertThat(e.getMessage(), containsString("var3"));
        }
    }
}
