package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests the default {@code body} implementation of {@link Action}.
 * The default method is a no‑op, so the test verifies that it does not
 * interact with the supplied {@link SaxEventInterpretationContext}
 * and does not throw any exception.
 */
public class Action_body_1_SBDTest {

    @Test
    public void testBody() throws Exception {
        // Arrange: create a mock interpretation context.
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // Use an anonymous concrete subclass of Action (the class is abstract).
        // All abstract methods are overridden with empty implementations.
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                    throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ic) throws ActionException {
                // no‑op
            }

            @Override
            public void finish(SaxEventInterpretationContext ic) throws ActionException {
                // no‑op
            }
        };

        // Act: invoke the default body method with a non‑null body string.
        action.body(ic, "sample body text");

        // Assert: the default implementation must not interact with the context.
        Mockito.verifyNoInteractions(ic);
    }
}
