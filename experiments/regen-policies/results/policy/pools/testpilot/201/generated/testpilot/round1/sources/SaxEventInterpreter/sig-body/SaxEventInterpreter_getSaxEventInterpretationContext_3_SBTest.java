package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_SBTest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange: create a simple Context and the interpretation context that the interpreter should expose
        Context context = new ContextBase();
        SaxEventInterpretationContext expectedInterpretationContext = new SaxEventInterpretationContext(context);

        // Create a concrete (anonymous) subclass of the abstract SaxEventInterpreter.
        // The subclass simply stores the interpretation context we created above.
        SaxEventInterpreter interpreter = new SaxEventInterpreter() {
            {
                // SaxEventInterpreter has a protected field named 'interpretationContext'.
                // Initialise it with the instance we want to verify.
                this.interpretationContext = expectedInterpretationContext;
            }

            // Minimal implementations of the abstract methods – they are not used in this test.
            @Override
            public void interpret(SaxEvent event) {
                // no‑op for this test
            }

            @Override
            public void addImplicitAction(Action action) {
                // no‑op for this test
            }

            @Override
            public void addInstanceAction(Action action) {
                // no‑op for this test
            }

            @Override
            public void addInstanceRule(String pattern, Action action) {
                // no‑op for this test
            }

            @Override
            public void addImplicitRule(String pattern, Action action) {
                // no‑op for this test
            }
        };

        // Act: retrieve the interpretation context via the method under test
        SaxEventInterpretationContext actualInterpretationContext = interpreter.getSaxEventInterpretationContext();

        // Assert: the returned object should be the exact same instance we supplied
        assertNotNull("The interpretation context should not be null", actualInterpretationContext);
        assertSame("The returned interpretation context must be the one set in the interpreter",
                expectedInterpretationContext, actualInterpretationContext);
    }
}
