package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 */
public class SaxEventInterpretationContext_getProperty_8_STest {

    @Test
    public void testGetProperty() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that returns a known value for a specific key.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the interpretation context and attach the mocked Context.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext();
        ic.setContext(mockContext);

        // Add a property that lives only in the interpretation context.
        ic.addProperty("localKey", "localValue");

        // ----- act & assert ---------------------------------------------------
        // 1. Property defined in the interpretation context should be returned.
        assertEquals("localValue", ic.getProperty("localKey"));

        // 2. Property not defined locally but defined in the attached Context
        //    should be delegated to the Context.
        assertEquals("ctxValue", ic.getProperty("ctxKey"));

        // 3. Unknown key should yield null.
        assertNull(ic.getProperty("unknownKey"));

        // 4. Null key should also yield null (no NPE).
        assertNull(ic.getProperty(null));

        // 5. Verify that the Context mock was queried exactly once for the
        //    delegated key.
        Mockito.verify(mockContext, Mockito.times(1)).getProperty("ctxKey");
    }
}
