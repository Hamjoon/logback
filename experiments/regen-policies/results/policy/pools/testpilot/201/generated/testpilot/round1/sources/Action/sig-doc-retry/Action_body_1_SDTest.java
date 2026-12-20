package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests the default implementation of {@link Action#body(SaxEventInterpretationContext, String)}.
 * The method is expected to be a no‑op: it should not throw, should not modify the
 * {@link SaxEventInterpretationContext}, and should not interact with it in any way.
 */
public class Action_body_1_SDTest {

    @Test
    public void testBody() throws ActionException {
        // Create a concrete instance of the abstract Action class using an anonymous subclass.
        // Only the abstract methods are overridden – we keep the default implementation of body().
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                    throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op
            }
        };

        // Mock the interpretation context – the default body implementation must not touch it.
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // Invoke the method with a non‑null body.
        action.body(ic, "some text");

        // Invoke the method with a null body (the contract allows null).
        action.body(ic, null);

        // Verify that the Action implementation performed no interaction with the context.
        Mockito.verifyNoInteractions(ic);
    }
}
