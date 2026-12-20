package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushModel_5_SBTest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create a mock Context and a ModelInterpretationContext instance
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to obtain the private modelStack field.
        // In the current implementation modelStack is a java.util.Stack, not a Deque.
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(mic);

        // Ensure the stack is initially empty
        int sizeBefore = modelStack.size();
        assertEquals("Pre‑condition: stack should be empty", 0, sizeBefore);

        // Create a mock Model to push onto the stack
        Model mockModel = Mockito.mock(Model.class);

        // Act: push the model
        mic.pushModel(mockModel);

        // Assert: stack size increased by one and the top element is the model we pushed
        int sizeAfter = modelStack.size();
        assertEquals("Stack size should increase by one after pushModel", sizeBefore + 1, sizeAfter);
        assertSame("The model on top of the stack should be the one that was pushed",
                mockModel, modelStack.peek());
    }
}
