package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushModel_5_STest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create a mock Context and the object under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to obtain the private model stack
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(mic);

        // The stack should be empty initially
        assertTrue("Model stack should be empty before push", modelStack.isEmpty());

        // Create two mock Model instances
        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);

        // Act: push the first model
        mic.pushModel(model1);

        // Assert: stack size is 1 and the top element is model1
        assertEquals("Model stack size after first push", 1, modelStack.size());
        assertSame("Top of stack should be the first model", model1, modelStack.peek());

        // Act: push the second model
        mic.pushModel(model2);

        // Assert: stack size is 2 and the top element is model2
        assertEquals("Model stack size after second push", 2, modelStack.size());
        assertSame("Top of stack should be the second model", model2, modelStack.peek());
    }
}
