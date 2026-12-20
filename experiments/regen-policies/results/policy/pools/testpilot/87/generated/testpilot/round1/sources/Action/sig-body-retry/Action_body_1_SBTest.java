package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class Action_body_1_SBTest {

    // Minimal concrete Action implementation needed for instantiation.
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // no‑op
        }

        // The version of Action used in this project declares an abstract
        // end method that takes a String argument. Implement it as a no‑op.
        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op
        }
    }

    @Test
    public void testBody() throws Exception {
        // Arrange: create a concrete Action and a mocked interpretation context.
        Action action = new TestAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        String body = "sample body text";

        // Act: invoke the body method (which is a NOP in the base class).
        action.body(mockContext, body);

        // Assert: no exception was thrown and the context was not interacted with.
        Mockito.verifyNoInteractions(mockContext);
    }
}
