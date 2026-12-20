package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class OptionHelper_substVars_6_SBTest {

    @Test
    public void testSubstVars() throws Exception {
        // ----- happy path: variable is resolved from the first PropertyContainer -----
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc0.getProperty("myVar")).thenReturn("value");
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class); // empty second container

        String resolved = OptionHelper.substVars("prefix-${myVar}-suffix", pc0, pc1);
        assertEquals("prefix-value-suffix", resolved);

        // ----- variable not found in either container: the placeholder is replaced with
        //      the special undefined marker "<var>_IS_UNDEFINED" -----
        String undefined = OptionHelper.substVars("unknown-${nope}", pc0, pc1);
        assertEquals("unknown-nope_IS_UNDEFINED", undefined);
        // also keep a more flexible assertion in case the implementation changes format
        assertThat(undefined, containsString("nope_IS_UNDEFINED"));

        // ----- null input should raise IllegalArgumentException -----
        try {
            OptionHelper.substVars(null, pc0, pc1);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // ----- malformed placeholder should raise ScanException -----
        try {
            OptionHelper.substVars("bad-${", pc0, pc1);
            fail("Expected ScanException for malformed placeholder");
        } catch (ScanException ignored) {
            // expected
        }
    }
}
