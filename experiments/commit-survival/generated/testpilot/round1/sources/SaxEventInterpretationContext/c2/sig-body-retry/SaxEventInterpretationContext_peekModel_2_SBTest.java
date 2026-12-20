package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_SBTest {

    @Test
    public void testPeekModel() {
        // Create the required collaborators for the constructor.
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create a fresh interpretation context with the mocked collaborators.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // When the model stack is empty, peekModel() must return null.
        assertNull("peekModel should return null when the model stack is empty", ctx.peekModel());

        // Push a mock Model onto the stack.
        Model mockModel = Mockito.mock(Model.class);
        ctx.pushModel(mockModel);

        // Now peekModel() must return the same instance that was pushed.
        Model peeked = ctx.peekModel();
        assertSame("peekModel should return the model that is on top of the stack", mockModel, peeked);
    }
}
