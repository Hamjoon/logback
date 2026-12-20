package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer, PropertyContainer)}.
 */
public class OptionHelper_substVars_6_SBTest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange: create two property containers with distinct variables
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 knows only var0
        Mockito.when(pc0.getProperty("var0")).thenReturn("value0");
        // pc1 knows only var1
        Mockito.when(pc1.getProperty("var1")).thenReturn("value1");

        String input = "prefix-${var0}-${var1}-${var2}-suffix";

        // Act: perform substitution
        String result = OptionHelper.substVars(input, pc0, pc1);

        // Assert: variables found in pc0 and pc1 are replaced,
        // unknown variables are rendered as <name>_IS_UNDEFINED
        String expected = "prefix-value0-value1-var2_IS_UNDEFINED-suffix";
        assertThat(result, is(expected));

        // Verify that the property containers were queried correctly
        Mockito.verify(pc0).getProperty("var0");
        Mockito.verify(pc0).getProperty("var1"); // fallback – should be called and return null
        Mockito.verify(pc0).getProperty("var2");
        Mockito.verify(pc1).getProperty("var1");
        Mockito.verify(pc1).getProperty("var2");
    }
}
