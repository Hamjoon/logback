package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer, PropertyContainer)}.
 */
public class OptionHelper_substVars_6_SBDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Mock the two PropertyContainer instances
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 supplies the variable "name"
        Mockito.when(pc0.getProperty("name")).thenReturn("World");
        // pc0 does not know "city"
        Mockito.when(pc0.getProperty(Mockito.eq("city"))).thenReturn(null);
        // pc0 does not know any other variable
        Mockito.when(pc0.getProperty(Mockito.anyString())).thenReturn(null);

        // pc1 does not know any variable by default
        Mockito.when(pc1.getProperty(Mockito.anyString())).thenReturn(null);
        // pc1 supplies the variable "city"
        Mockito.when(pc1.getProperty("city")).thenReturn("Paris");

        // --------------------------------------------------------------------
        // 1. Successful substitution using the first PropertyContainer (pc0)
        // --------------------------------------------------------------------
        String simple = OptionHelper.substVars("Hello ${name}!", pc0, pc1);
        assertEquals("Hello World!", simple);

        // --------------------------------------------------------------------
        // 2. Successful substitution using the second PropertyContainer (pc1)
        // --------------------------------------------------------------------
        String second = OptionHelper.substVars("Welcome to ${city}", pc0, pc1);
        assertEquals("Welcome to Paris", second);

        // --------------------------------------------------------------------
        // 3. Missing variable should result in a ScanException
        // --------------------------------------------------------------------
        try {
            OptionHelper.substVars("Missing ${unknown}", pc0, pc1);
            fail("Expected ScanException because variable 'unknown' is not defined");
        } catch (ScanException e) {
            // Verify that the exception message mentions the missing variable name
            assertThat(e.getMessage(), Matchers.containsString("unknown"));
        }
    }
}
