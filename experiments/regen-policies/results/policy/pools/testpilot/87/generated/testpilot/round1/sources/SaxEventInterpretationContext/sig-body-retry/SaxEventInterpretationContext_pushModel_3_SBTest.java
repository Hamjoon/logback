package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_pushModel_3_SBTest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // The class under test requires both a Context and a SaxEventInterpreter
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Create mock Model instances to push onto the internal stack
        Model firstModel = Mockito.mock(Model.class);
        Model secondModel = Mockito.mock(Model.class);

        // Act: push the models in sequence
        ic.pushModel(firstModel);
        ic.pushModel(secondModel);

        // Use reflection to access the private modelStack field
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ic);

        // Assert: the stack should contain both models, with the second one on top
        assertEquals("Model stack size should be 2 after two pushes", 2, modelStack.size());
        assertSame("Top of the stack should be the second model pushed", secondModel, modelStack.peek());

        // Pop the top element to verify the underlying order
        Model popped = modelStack.pop();
        assertSame("Popped element should be the second model", secondModel, popped);
        assertSame("Now the top should be the first model", firstModel, modelStack.peek());
    }
}
