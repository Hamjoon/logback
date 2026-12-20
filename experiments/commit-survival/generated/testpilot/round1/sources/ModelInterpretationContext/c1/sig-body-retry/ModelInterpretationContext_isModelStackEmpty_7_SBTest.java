package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isModelStackEmpty_7_SBTest {

    @Test
    public void testIsModelStackEmpty() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // The model stack should be empty right after construction
        assertTrue("Model stack should be empty initially", mic.isModelStackEmpty());

        // Use reflection to obtain the private modelStack field
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(mic);

        // Act: push a dummy Model onto the stack
        Model dummyModel = Mockito.mock(Model.class);
        modelStack.push(dummyModel);

        // Assert: the stack is no longer empty
        assertFalse("Model stack should not be empty after pushing a model", mic.isModelStackEmpty());

        // Act: pop the model back off
        modelStack.pop();

        // Assert: the stack is empty again
        assertTrue("Model stack should be empty after popping the model", mic.isModelStackEmpty());
    }
}
