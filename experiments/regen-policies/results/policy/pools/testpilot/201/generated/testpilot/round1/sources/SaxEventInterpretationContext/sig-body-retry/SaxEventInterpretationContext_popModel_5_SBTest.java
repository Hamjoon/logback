package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_popModel_5_SBTest {

    @Test
    public void testPopModel() {
        // Arrange: create a context and a SaxEventInterpreter (both can be mocks)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // SaxEventInterpretationContext requires a Context and a SaxEventInterpreter
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Create a mock Model and push it onto the internal stack
        Model mockModel = Mockito.mock(Model.class);
        interpretationContext.pushModel(mockModel);

        // Act: pop the model
        Model poppedModel = interpretationContext.popModel();

        // Assert: the popped model is the same instance that was pushed
        assertSame("popModel should return the model that was pushed", mockModel, poppedModel);

        // Additional sanity check: the stack should now be empty, so another pop should fail
        try {
            interpretationContext.popModel();
            fail("Expected EmptyStackException when popping from an empty model stack");
        } catch (EmptyStackException expected) {
            // Expected exception – test passes
        }
    }
}
