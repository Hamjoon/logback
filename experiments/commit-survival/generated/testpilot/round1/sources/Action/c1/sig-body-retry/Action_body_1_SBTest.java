package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.fail;

/**
 * Tests the default implementation of {@link Action#body(SaxEventInterpretationContext, String)}.
 * The method is a no‑op, therefore the test verifies that it does not throw
 * and does not interact with the supplied {@link SaxEventInterpretationContext}.
 */
public class Action_body_1_SBTest {

    /**
     * Simple concrete {@link Action} implementation required to instantiate the abstract class.
     */
    private static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op
        }
    }

    @Test
    public void testBody() {
        // Arrange: a mock interpretation context and a sample body string.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        String body = "sample body text";

        DummyAction action = new DummyAction();

        // Act & Assert: calling body must not throw and must not touch the context.
        try {
            action.body(mockContext, body);
        } catch (ActionException e) {
            fail("ActionException should not be thrown by the default body implementation");
        }

        // Verify that the mock context received no interactions.
        Mockito.verifyNoInteractions(mockContext);
    }
}
