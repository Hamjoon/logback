package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 * Verifies that a key present in the internal properties map is returned,
 * otherwise the request is delegated to the associated {@link Context}.
 */
public class SaxEventInterpretationContext_getProperty_7_SDTest {

    @Test
    public void testGetProperty() {
        // Arrange: mock a Context that returns a value for a specific key
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the interpretation context with the mocked Context
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext);

        // Add a substitution property that should be found in the internal map
        ic.addSubstitutionProperty("localKey", "localValue");

        // Act & Assert: value from internal map takes precedence
        assertEquals("localValue", ic.getProperty("localKey"));

        // Act & Assert: value not in internal map is delegated to the Context
        assertEquals("ctxValue", ic.getProperty("ctxKey"));

        // Act & Assert: unknown key yields null (neither map nor Context has it)
        assertNull(ic.getProperty("missingKey"));
    }
}
