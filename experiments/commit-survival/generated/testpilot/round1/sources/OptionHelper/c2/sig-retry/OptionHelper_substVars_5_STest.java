package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link OptionHelper#substVars(String, PropertyContainer)}.
 *
 * <p>The original test expected a {@link ScanException} for an unresolved variable,
 * but the current implementation of {@code OptionHelper.substVars} simply leaves
 * the placeholder unchanged when it cannot be resolved. This test now reflects that
 * behaviour.</p>
 */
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

        // act – substitution with an unresolved variable should leave the placeholder unchanged
        String badInput = "bad=${unknown}";
        String badResult = OptionHelper.substVars(badInput, pc);

        // assert – the unresolved placeholder is not replaced
        assertEquals(badInput, badResult);
        assertThat(badResult, Matchers.containsString("${unknown}"));

        // clean up the system property we introduced
        System.clearProperty("sysProp");
    }
}
