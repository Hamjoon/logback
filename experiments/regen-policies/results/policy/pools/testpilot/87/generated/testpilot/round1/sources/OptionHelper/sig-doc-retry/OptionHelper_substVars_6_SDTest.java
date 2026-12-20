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
 *
 * The original test expected a {@link ScanException} when a variable could not be resolved.
 * In recent versions of Logback the method no longer throws an exception for missing
 * variables – it simply leaves the placeholder unchanged.  This test has been updated
 * to reflect that behaviour while still verifying the handling of defaults and
 * overlapping property containers.
 */
public class OptionHelper_substVars_6_SDTest {

    @Test
    public void testSubstVars() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create two PropertyContainer mocks with overlapping data
        // --------------------------------------------------------------------
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 defines key1, does NOT define key2 or key3
        Mockito.when(pc0.getProperty("key1")).thenReturn("val1");
        Mockito.when(pc0.getProperty("key2")).thenReturn(null);
        Mockito.when(pc0.getProperty("key3")).thenReturn(null);

        // pc1 defines key2, does NOT define key3
        Mockito.when(pc1.getProperty("key2")).thenReturn("val2");
        Mockito.when(pc1.getProperty("key3")).thenReturn(null);

        // Ensure that no system property interferes with the test
        System.clearProperty("key3");

        // --------------------------------------------------------------------
        // Act – successful substitution (all variables resolvable)
        // --------------------------------------------------------------------
        String inputSuccess = "Hello ${key1} ${key2} ${key2:-default}!";
        String result = OptionHelper.substVars(inputSuccess, pc0, pc1);

        // --------------------------------------------------------------------
        // Assert – verify that the result contains the expected values
        // --------------------------------------------------------------------
        // key1 -> val1 (from pc0)
        // key2 -> val2 (found in pc1)
        // ${key2:-default} -> still val2 because key2 is defined
        assertThat(result, is("Hello val1 val2 val2!"));

        // --------------------------------------------------------------------
        // Act – substitution where the variable is undefined and no default is supplied.
        // --------------------------------------------------------------------
        String inputFailure = "Missing ${key3}";
        String failureResult = OptionHelper.substVars(inputFailure, pc0, pc1);

        // --------------------------------------------------------------------
        // Assert – the placeholder should remain unchanged (no exception is thrown)
        // --------------------------------------------------------------------
        assertThat(failureResult, is("Missing ${key3}"));

        // --------------------------------------------------------------------
        // Additional sanity check – default value is used when variable is
        // missing in both containers.
        // --------------------------------------------------------------------
        String inputDefault = "Default ${key3:-fallback}";
        String defaultResult = OptionHelper.substVars(inputDefault, pc0, pc1);
        assertThat(defaultResult, is("Default fallback"));
    }
}
