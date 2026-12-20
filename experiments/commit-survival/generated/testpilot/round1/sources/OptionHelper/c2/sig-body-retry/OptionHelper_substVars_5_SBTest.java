package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_substVars_5_SBTest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange: mock a PropertyContainer
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("name")).thenReturn("World");
        Mockito.when(pc.getProperty("missing")).thenReturn(null);

        // Act & Assert: simple variable substitution
        String simple = OptionHelper.substVars("Hello ${name}!", pc);
        assertEquals("Hello World!", simple);

        // Act & Assert: default value when property is missing
        String withDefault = OptionHelper.substVars("Value ${missing:-default}", pc);
        assertEquals("Value default", withDefault);

        // Act & Assert: malformed expression should raise an exception.
        // OptionHelper currently throws IllegalArgumentException for an unclosed token,
        // so we assert that behaviour.
        try {
            OptionHelper.substVars("Bad ${unclosed", pc);
            fail("Expected IllegalArgumentException for malformed variable expression");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
