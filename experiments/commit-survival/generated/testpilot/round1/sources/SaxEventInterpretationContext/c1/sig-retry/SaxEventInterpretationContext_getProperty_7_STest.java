package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getProperty_7_STest {

    @Test
    public void testGetProperty() {
        // 1. Create a real Context and set a property on it
        Context context = new ContextBase();
        context.putProperty("sharedKey", "valueFromContext");

        // 2. Provide a minimal SaxEventInterpreter implementation required by the constructor
        SaxEventInterpreter interpreter = new SaxEventInterpreter() {
            @Override
            public void interpret(SaxEvent event) {
                // No‑op – the interpreter is not used in this test
            }
        };

        // 3. Create the SaxEventInterpretationContext with the Context and the stub interpreter
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, interpreter);

        // 4. Property should be retrieved from the underlying Context when not defined locally
        assertEquals("valueFromContext", ic.getProperty("sharedKey"));

        // 5. Define a local property that overrides the Context property
        ic.addSubstitutionProperty("sharedKey", "valueFromInterpretationContext");
        assertEquals("valueFromInterpretationContext", ic.getProperty("sharedKey"));

        // 6. A key that does not exist anywhere should return null
        assertNull(ic.getProperty("nonexistentKey"));
    }
}
