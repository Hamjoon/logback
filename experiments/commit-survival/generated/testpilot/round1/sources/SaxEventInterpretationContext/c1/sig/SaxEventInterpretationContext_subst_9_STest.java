package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpretationContext_subst_9_STest {

    @Test
    public void testSubst() {
        // Arrange: create a real Context and set a property on it
        ContextBase context = new ContextBase();
        context.putProperty("ctxProp", "ctxValue");

        // Create the SaxEventInterpretationContext with the above context
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context);
        // Put a property directly into the interpretation context (local property)
        ic.putProperty("localProp", "localValue");

        // Input string containing placeholders for a context property, a local property,
        // and a missing property (which should remain unchanged)
        String input = "Value1=${ctxProp}, Value2=${localProp}, Value3=${missing}";

        // Act: perform substitution
        String result = ic.subst(input);

        // Assert: verify that known properties are substituted and unknown ones stay as‑is
        String expected = "Value1=ctxValue, Value2=localValue, Value3=${missing}";
        assertEquals(expected, result);

        // Additional check: passing null should return null (no NPE)
        assertNull(ic.subst(null));
    }
}
