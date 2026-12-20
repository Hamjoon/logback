package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link OptionHelper#substVars(String, PropertyContainer)} and the
 * strict variant {@link OptionHelper#substVars(String, PropertyContainer, boolean)}.
 *
 * The original test expected a {@link ScanException} from the non‑strict
 * {@code substVars} method, which simply leaves unknown placeholders untouched.
 * The test now uses the strict overload (third argument {@code true}) that
 * throws a {@code ScanException} when a variable cannot be resolved.
 */
public class OptionHelper_substVars_5_STest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange: mock a PropertyContainer that supplies values for two variables
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("name")).thenReturn("Alice");
        Mockito.when(pc.getProperty("place")).thenReturn("Wonderland");

        // Act: substitute variables that are present
        String input = "Hello ${name}, welcome to ${place}!";
        String result = OptionHelper.substVars(input, pc);

        // Assert: the placeholders are correctly replaced
        assertEquals("Hello Alice, welcome to Wonderland!", result);

        // Act & Assert: a missing variable should cause a ScanException when using the strict mode
        String missingVar = "Missing ${unknown}";
        try {
            // The third argument 'true' enables strict mode (throw on undefined variable)
            OptionHelper.substVars(missingVar, pc, true);
            fail("Expected ScanException for undefined variable");
        } catch (ScanException e) {
            // Verify that the exception message mentions the missing key
            assertThat(e.getMessage(), Matchers.containsString("unknown"));
        }
    }
}
