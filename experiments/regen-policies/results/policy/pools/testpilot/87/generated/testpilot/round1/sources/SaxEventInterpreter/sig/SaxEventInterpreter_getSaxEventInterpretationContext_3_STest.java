package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_STest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Create a minimal concrete interpreter (SaxEventInterpreter is abstract)
        SaxEventInterpreter interpreter = new SaxEventInterpreter() {
            @Override
            public void interpretEvent(SaxEvent event) {
                // No‑op for the purpose of this test
            }
        };

        // Prepare a Context and the corresponding interpretation context
        Context context = new ContextBase();
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(context, interpreter);

        // Wire the interpretation context into the interpreter
        interpreter.setInterpretationContext(interpretationContext);

        // Retrieve via the method under test
        SaxEventInterpretationContext retrieved = interpreter.getSaxEventInterpretationContext();

        // Verify that the retrieved object is the same one we set
        assertNotNull("The interpretation context should not be null", retrieved);
        assertSame("The retrieved context must be the one that was set", interpretationContext, retrieved);
    }
}
