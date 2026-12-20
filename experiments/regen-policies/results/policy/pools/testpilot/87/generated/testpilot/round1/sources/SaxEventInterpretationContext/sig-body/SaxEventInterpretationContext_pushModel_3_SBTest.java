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
        // Arrange: create a mock Context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext);

        // Create a mock Model to push onto the stack
        Model firstModel = Mockito.mock(Model.class);
        Model secondModel = Mockito.mock(Model.class);

        // Act: push the first model, then a second one
        ic.pushModel(firstModel);
        ic.pushModel(secondModel);

        // Use reflection to obtain the private modelStack field
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ic);

        // Assert: the stack should contain both models in the correct order
        assertEquals("Model stack size should be 2 after two pushes", 2, modelStack.size());
        assertSame("Top of the stack should be the second model pushed", secondModel, modelStack.peek());

        // Pop the top element to verify the underlying order
        Model popped = modelStack.pop();
        assertSame("Popped element should be the second model", secondModel, popped);
        assertSame("Now the top should be the first model", firstModel, modelStack.peek());
    }
}
