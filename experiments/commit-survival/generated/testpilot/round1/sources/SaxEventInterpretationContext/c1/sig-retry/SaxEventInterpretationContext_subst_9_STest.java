package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_subst_9_STest {

    /**
     * Minimal stub of {@link SaxEventInterpreter} that does nothing.
     * It only exists so that we can construct a {@link SaxEventInterpretationContext}
     * without pulling in the whole Joran machinery.
     */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {

        DummySaxEventInterpreter(Context context) {
            super(context);
        }

        @Override
        protected void addImplicitRules(Interpreter interpreter) {
            // No implicit rules needed for this test.
        }

        @Override
        protected void addInstanceConverter(Class<?> clazz) {
            // No converters needed for this test.
        }

        @Override
        protected void addInstanceConverter(String className) {
            // No converters needed for this test.
        }

        @Override
        protected void addInstanceConverter(Class<?> clazz, String alias) {
            // No converters needed for this test.
        }
    }

    @Test
    public void testSubst() {
        // Arrange: create a real Context and set a property on it
        ContextBase context = new ContextBase();
        context.putProperty("ctxProp", "ctxValue");

        // Create a dummy interpreter (required by SaxEventInterpretationContext)
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(context);

        // Create the SaxEventInterpretationContext with the above context and interpreter
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, interpreter);

        // Put a property directly into the interpretation context (local property)
        ic.addProperty("localProp", "localValue");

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
