package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer)}.
 */
public class OptionHelper_substVars_5_SDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange – a mock PropertyContainer that knows one property
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("myVar")).thenReturn("value");
        Mockito.when(pc.getProperty("emptyVar")).thenReturn("");
        Mockito.when(pc.getProperty("missingVar")).thenReturn(null);

        // 1. Simple substitution works
        String input1 = "prefix-${myVar}-suffix";
        String expected1 = "prefix-value-suffix";
        assertEquals(expected1, OptionHelper.substVars(input1, pc));

        // 2. Substitution of an empty property yields the empty string
        String input2 = "start-${emptyVar}-end";
        String expected2 = "start--end";
        assertEquals(expected2, OptionHelper.substVars(input2, pc));

        // 3. Unresolved variable should cause a ScanException
        String input3 = "unresolved-${missingVar}";
        try {
            OptionHelper.substVars(input3, pc);
            fail("Expected ScanException for unresolved variable");
        } catch (ScanException e) {
            // expected – verify the message contains the missing variable name
            assertTrue(e.getMessage().contains("missingVar"));
        }

        // 4. A string without any placeholders is returned unchanged
        String input4 = "no-placeholders-here";
        assertEquals(input4, OptionHelper.substVars(input4, pc));
    }
}
