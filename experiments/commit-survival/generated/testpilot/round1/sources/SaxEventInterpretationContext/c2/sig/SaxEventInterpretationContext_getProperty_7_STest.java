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

        // Create the interpretation context with the mocked Context.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext);

        // Verify that a key not present locally falls back to the Context.
        assertEquals("ctxValue", ic.getProperty("ctxKey"));

        // Add a local property and verify it is returned.
        ic.setProperty("localKey", "localValue");
        assertEquals("localValue", ic.getProperty("localKey"));

        // Add a local property with the same name as a Context property.
        // Local properties must take precedence over Context properties.
        ic.setProperty("ctxKey", "localOverride");
        assertEquals("localOverride", ic.getProperty("ctxKey"));

        // A null key should safely return null (no NPE).
        assertNull(ic.getProperty(null));
    }
}
