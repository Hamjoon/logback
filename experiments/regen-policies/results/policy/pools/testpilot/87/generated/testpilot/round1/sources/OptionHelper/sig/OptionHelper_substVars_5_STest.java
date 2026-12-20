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
        // Arrange: mock a PropertyContainer that supplies values for two variables
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("name")).thenReturn("Alice");
        Mockito.when(pc.getProperty("place")).thenReturn("Wonderland");

        // Act: substitute variables that are present
        String input = "Hello ${name}, welcome to ${place}!";
        String result = OptionHelper.substVars(input, pc);

        // Assert: the placeholders are correctly replaced
        assertEquals("Hello Alice, welcome to Wonderland!", result);

        // Act & Assert: a missing variable should cause a ScanException
        String missingVar = "Missing ${unknown}";
        try {
            OptionHelper.substVars(missingVar, pc);
            fail("Expected ScanException for undefined variable");
        } catch (ScanException e) {
            // Verify that the exception message mentions the missing key
            assertThat(e.getMessage(), Matchers.containsString("unknown"));
        }
    }
}
