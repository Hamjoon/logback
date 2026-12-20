package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 *
 * The method should first look for the key in its own substitution properties map.
 * If the key is not present there, it must delegate the lookup to the associated
 * {@link Context}.
 */
public class SaxEventInterpretationContext_getProperty_8_SDTest {

    @Test
    public void testGetProperty() {
        // Arrange: mock a Context that returns a known value for a specific key.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Mock a SaxEventInterpreter – its behaviour is not needed for this test.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the SaxEventInterpretationContext with the mocked Context and interpreter.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Add a substitution property that should be found directly in the context.
        ic.addSubstitutionProperty("localKey", "localValue");

        // Act & Assert: key present in the local map.
        assertEquals("localValue", ic.getProperty("localKey"));

        // Act & Assert: key not in the local map, should be delegated to the Context.
        assertEquals("ctxValue", ic.getProperty("ctxKey"));

        // Act & Assert: key absent from both maps should yield null.
        assertNull(ic.getProperty("missingKey"));
    }
}
