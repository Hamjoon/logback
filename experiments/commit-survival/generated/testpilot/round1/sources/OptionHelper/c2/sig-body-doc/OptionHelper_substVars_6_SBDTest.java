package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer, PropertyContainer)}.
 */
public class OptionHelper_substVars_6_SBDTest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange: create two PropertyContainer mocks
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 supplies "var0", pc1 supplies "var1"
        Mockito.when(pc0.getProperty("var0")).thenReturn("value0");
        Mockito.when(pc0.getProperty(Mockito.anyString())).thenReturn(null); // default null for others
        Mockito.when(pc1.getProperty("var1")).thenReturn("value1");
        Mockito.when(pc1.getProperty(Mockito.anyString())).thenReturn(null); // default null for others

        // Input string containing variables from both containers and an unknown variable
        String input = "prefix-${var0}-${var1}-${unknown}-suffix";

        // Act
        String result = OptionHelper.substVars(input, pc0, pc1);

        // Assert: known variables are substituted, unknown variable stays unchanged
        String expected = "prefix-value0-value1-${unknown}-suffix";
        assertEquals(expected, result);
    }
}
