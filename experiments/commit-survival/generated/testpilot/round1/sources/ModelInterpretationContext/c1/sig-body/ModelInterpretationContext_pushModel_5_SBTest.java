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
        // Arrange: mock the required Context and Model objects
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Create the object under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to obtain the private modelStack field
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(mic);

        // Pre‑condition: the stack should be empty
        assertTrue("Stack should be empty before push", modelStack.isEmpty());

        // Act: push the model
        mic.pushModel(mockModel);

        // Assert: the stack now contains exactly one element, which is the model we pushed
        assertEquals("Stack size should be 1 after push", 1, modelStack.size());
        assertSame("Top of stack should be the model that was pushed", mockModel, modelStack.peek());
    }
}
