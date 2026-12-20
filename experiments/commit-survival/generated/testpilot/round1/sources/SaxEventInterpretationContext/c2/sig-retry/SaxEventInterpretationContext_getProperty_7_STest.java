package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 */
public class SaxEventInterpretationContext_getProperty_7_STest {

    @Test
    public void testGetProperty() {
        // ----- arrange -----
        // Mock a Context that returns a known value for a given key.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Mock a SaxEventInterpreter (its behaviour is not needed for this test).
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the interpretation context with the mocked Context and interpreter.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Verify that a key not present locally falls back to the Context.
        assertEquals("ctxValue", ic.getProperty("ctxKey"));

        // Add a local property and verify it is returned.
        ic.putProperty("localKey", "localValue");
        assertEquals("localValue", ic.getProperty("localKey"));

        // Add a local property with the same name as a Context property.
        // Local properties must take precedence over Context properties.
        ic.putProperty("ctxKey", "localOverride");
        assertEquals("localOverride", ic.getProperty("ctxKey"));

        // A null key should safely return null (no NPE).
        assertNull(ic.getProperty(null));
    }
}
