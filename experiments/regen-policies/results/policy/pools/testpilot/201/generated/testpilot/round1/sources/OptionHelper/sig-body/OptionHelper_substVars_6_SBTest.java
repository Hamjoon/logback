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
 * The test covers:
 * <ul>
 *   <li>Successful substitution using the first PropertyContainer.</li>
 *   <li>Graceful handling of an undefined variable (the variable is left unchanged).</li>
 *   <li>IllegalArgumentException when the input string is {@code null}.</li>
 * </ul>
 */
public class OptionHelper_substVars_6_SBTest {

    @Test
    public void testSubstVars() throws ScanException {
        // --------------------------------------------------------------------
        // 1. Successful substitution using the first PropertyContainer (pc0)
        // --------------------------------------------------------------------
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = null; // not used in this test

        // pc0 provides a value for the variable "name"
        Mockito.when(pc0.getProperty("name")).thenReturn("World");

        String input1 = "Hello ${name}!";
        String expected1 = "Hello World!";

        String result1 = OptionHelper.substVars(input1, pc0, pc1);
        assertThat("Variable should be substituted with value from pc0", result1, is(expected1));

        // --------------------------------------------------------------------
        // 2. Undefined variable – the placeholder should remain unchanged
        // --------------------------------------------------------------------
        String input2 = "Value ${missing}";
        String expected2 = "Value ${missing}";

        String result2 = OptionHelper.substVars(input2, pc0, pc1);
        assertThat("Undefined variable should be left as‑is", result2, is(expected2));

        // --------------------------------------------------------------------
        // 3. Null input – should throw IllegalArgumentException
        // --------------------------------------------------------------------
        try {
            OptionHelper.substVars(null, pc0, pc1);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException e) {
            // expected – verify message contains hint about null input
            assertThat(e.getMessage(), containsString("input"));
        }
    }
}
