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
        // Mock the two PropertyContainer arguments
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 supplies "name" → "World"
        Mockito.when(pc0.getProperty("name")).thenReturn("World");
        // pc0 does not know "missing" or "second"
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);
        Mockito.when(pc0.getProperty("second")).thenReturn(null);
        // pc1 supplies "second" → "SecondValue"
        Mockito.when(pc1.getProperty("second")).thenReturn("SecondValue");
        // pc1 does not know "missing"
        Mockito.when(pc1.getProperty("missing")).thenReturn(null);

        // -----------------------------------------------------------------
        // 1. Successful substitution from the first PropertyContainer (pc0)
        // -----------------------------------------------------------------
        String simple = OptionHelper.substVars("Hello ${name}!", pc0, pc1);
        assertEquals("Hello World!", simple);

        // -----------------------------------------------------------------
        // 2. Successful substitution from the second PropertyContainer (pc1)
        // -----------------------------------------------------------------
        String fromSecond = OptionHelper.substVars("From ${second}", pc0, pc1);
        assertEquals("From SecondValue", fromSecond);

        // -----------------------------------------------------------------
        // 3. Missing variable should result in a ScanException
        // -----------------------------------------------------------------
        try {
            OptionHelper.substVars("Value ${missing}", pc0, pc1);
            fail("Expected ScanException because variable 'missing' is not defined");
        } catch (ScanException e) {
            // Verify that the exception message mentions the missing variable name
            assertThat(e.getMessage(), Matchers.containsString("missing"));
        }
    }
}
