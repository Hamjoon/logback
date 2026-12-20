package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_substVars_6_SDTest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange – create two mock PropertyContainers
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 knows "foo"
        Mockito.when(pc0.getProperty("foo")).thenReturn("bar");
        // pc0 does NOT know "missing"
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);
        // pc1 knows "missing"
        Mockito.when(pc1.getProperty("missing")).thenReturn("foundInPc1");

        // 1. Simple substitution from the first container
        String simple = OptionHelper.substVars("Value is ${foo}", pc0, pc1);
        assertEquals("Value is bar", simple);

        // 2. Variable not found in either container – should be replaced with the
        //    “<name>_IS_UNDEFINED” token (the behaviour of OptionHelper)
        String undefined = OptionHelper.substVars("Value is ${unknown}", pc0, pc1);
        assertEquals("Value is unknown_IS_UNDEFINED", undefined);

        // 3. Variable found only in the second container
        String fromSecond = OptionHelper.substVars("From pc1 ${missing}", pc0, pc1);
        assertEquals("From pc1 foundInPc1", fromSecond);

        // 4. Default value syntax when variable is missing
        String withDefault = OptionHelper.substVars("Default ${missing2:-defaultValue}", pc0, pc1);
        assertEquals("Default defaultValue", withDefault);

        // 5. Malformed input should raise ScanException
        try {
            OptionHelper.substVars("Bad ${unclosed", pc0, pc1);
            fail("Expected ScanException due to missing closing brace");
        } catch (ScanException e) {
            // expected – optionally verify message contains hint about unclosed variable
            assertTrue(e.getMessage().contains("unclosed"));
        }
    }
}
