package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer)}.
 */
public class OptionHelper_substVars_5_STest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange: mock a PropertyContainer that returns a value for "name"
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("name")).thenReturn("World");
        // For an unknown property, return null (the default behavior of the mock)
        Mockito.when(pc.getProperty("missing")).thenReturn(null);

        // Act & Assert: variable substitution works for a known property
        String withKnown = OptionHelper.substVars("Hello ${name}!", pc);
        assertEquals("Hello World!", withKnown);

        // Act & Assert: unknown variables are replaced with the undefined marker
        String withUnknown = OptionHelper.substVars("Missing ${missing}!", pc);
        assertEquals("Missing missing_IS_UNDEFINED!", withUnknown);
    }
}
