package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#subst(String)}.
 */
public class SaxEventInterpretationContext_subst_9_STest {

    @Test
    public void testSubst() {
        // Arrange: create a real Context and put a property into it
        ContextBase context = new ContextBase();
        context.putProperty("myProp", "value");

        // Mock a SaxEventInterpreter – SaxEventInterpretationContext only needs it for construction
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the interpretation context under test
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, interpreter);

        // Act & Assert: normal substitution
        String substituted = ic.subst("Hello ${myProp}");
        assertEquals("Hello value", substituted);

        // Act & Assert: unknown variable should remain unchanged
        String unchanged = ic.subst("Path ${unknown}");
        assertEquals("Path ${unknown}", unchanged);

        // Act & Assert: null input should yield null output
        assertNull(ic.subst(null));
    }
}
