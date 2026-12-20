package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class OptionHelper_substVars_5_STest {

    @Test
    public void testSubstVars() throws Exception {
        // arrange – set a system property and mock a PropertyContainer
        System.setProperty("sysProp", "sysValue");
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("foo")).thenReturn("bar");

        // act – successful substitution using both the PropertyContainer and system properties
        String input = "value=${foo}, sys=${sysProp}";
        String expected = "value=bar, sys=sysValue";
        String result = OptionHelper.substVars(input, pc);

        // assert – verify the substitution result
        assertEquals(expected, result);

        // act & assert – an unresolved variable must cause a ScanException
        String badInput = "bad=${unknown}";
        try {
            OptionHelper.substVars(badInput, pc);
            fail("Expected ScanException for unresolved variable");
        } catch (ScanException e) {
            assertThat(e.getMessage(), Matchers.containsString("Could not resolve"));
        } finally {
            // clean up the system property we introduced
            System.clearProperty("sysProp");
        }
    }
}
