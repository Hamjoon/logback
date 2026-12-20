package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_popModel_5_SBTest {

    @Test
    public void testPopModel() {
        // Arrange: create mocks for Context and SaxEventInterpreter
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Arrange: create a mock Model and push it onto the internal stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Act: pop the model
        Model poppedModel = ic.popModel();

        // Assert: the popped model is the same instance that was pushed
        assertSame("popModel should return the model that was pushed", mockModel, poppedModel);

        // Assert: the stack is now empty – a second pop should throw EmptyStackException
        try {
            ic.popModel();
            fail("Expected EmptyStackException when popping from an empty model stack");
        } catch (EmptyStackException expected) {
            // expected behaviour
        }
    }
}
