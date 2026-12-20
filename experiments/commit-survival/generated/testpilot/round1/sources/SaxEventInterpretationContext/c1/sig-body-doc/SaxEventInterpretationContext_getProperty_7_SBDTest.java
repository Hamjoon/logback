package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 * Verifies that a property present in the internal map is returned directly,
 * while a missing property is delegated to the associated {@link Context}.
 */
public class SaxEventInterpretationContext_getProperty_7_SBDTest {

    @Test
    public void testGetProperty() {
        // Mock a Context that returns a known value for a specific key
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the interpretation context and wire the mock Context
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext();
        sic.setContext(mockContext);

        // Add a property directly to the interpretation context's property map
        sic.addSubstitutionProperty("localKey", "localValue");

        // 1. Property found in the internal map should be returned without delegating
        assertEquals("localValue", sic.getProperty("localKey"));

        // 2. Property not in the internal map should be fetched from the Context
        assertEquals("ctxValue", sic.getProperty("ctxKey"));

        // 3. Unknown property should result in null (neither map nor Context has it)
        assertNull(sic.getProperty("unknownKey"));
    }
}
