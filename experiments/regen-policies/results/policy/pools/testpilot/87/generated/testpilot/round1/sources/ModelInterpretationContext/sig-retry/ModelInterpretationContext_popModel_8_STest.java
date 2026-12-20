package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class ModelInterpretationContext_popModel_8_STest {

    @Test
    public void testPopModel() throws Exception {
        // Arrange: create a mock Context (required by the constructor) and two mock Model instances
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        Model firstModel = Mockito.mock(Model.class);
        Model secondModel = Mockito.mock(Model.class);

        // Act: push the models onto the internal stack
        mic.pushModel(firstModel);
        mic.pushModel(secondModel);

        // Verify internal stack size before pop (should be 2)
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<Model> stack = (Deque<Model>) stackField.get(mic);
        assertEquals("Stack should contain two models before pop", 2, stack.size());

        // Pop the top model and verify it is the second one we pushed
        Model poppedFirst = mic.popModel();
        assertSame("popModel should return the most recently pushed model", secondModel, poppedFirst);

        // After one pop the stack should contain only the first model
        assertEquals("Stack should contain one model after first pop", 1, stack.size());
        assertSame("Remaining model on stack should be the first one pushed", firstModel, stack.peek());

        // Pop again and verify we get the first model
        Model poppedSecond = mic.popModel();
        assertSame("Second pop should return the first model", firstModel, poppedSecond);

        // Stack should now be empty
        assertTrue("Stack should be empty after popping all models", stack.isEmpty());

        // Popping when the stack is empty should return null (current Logback behaviour)
        Model poppedWhenEmpty = mic.popModel();
        assertNull("popModel on an empty stack should return null", poppedWhenEmpty);
    }
}
