package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class SaxEventInterpretationContext_getProperty_8_STest {

    @Test
    public void testGetProperty() {
        // Mock a Context that returns a known property
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the InterpretationContext with the mocked Context
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext);

        // Set a property directly on the InterpretationContext
        ic.setProperty("localKey", "localValue");

        // 1. Property defined locally should be returned
        assertEquals("localValue", ic.getProperty("localKey"));

        // 2. Property not defined locally but defined in the Context should be returned
        assertEquals("ctxValue", ic.getProperty("ctxKey"));

        // 3. Unknown property should return null
        assertNull(ic.getProperty("unknownKey"));
    }
}
