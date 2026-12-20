package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer)}.
 */
public class OptionHelper_substVars_5_SDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange – a PropertyContainer that knows about one property
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("myVar")).thenReturn("value");

        // Act – substitute a string that contains a known variable
        String input = "Hello ${myVar} World";
        String substituted = OptionHelper.substVars(input, pc);

        // Assert – the variable is replaced correctly
        assertEquals("Hello value World", substituted);

        // Act – a string that references an unknown variable should be left unchanged
        String missingVar = "Missing ${unknown}";
        String result = OptionHelper.substVars(missingVar, pc);

        // Assert – the placeholder remains because the variable cannot be resolved
        assertEquals(missingVar, result);
        // Additionally, ensure the result still contains the unresolved placeholder text
        assertThat(result, containsString("${unknown}"));
    }
}
