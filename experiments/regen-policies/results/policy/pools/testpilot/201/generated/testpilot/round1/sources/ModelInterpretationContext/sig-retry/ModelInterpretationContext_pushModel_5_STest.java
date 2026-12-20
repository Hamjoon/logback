package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushModel_5_STest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create a fresh ModelInterpretationContext with a (mocked) Context and a mock Model
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        Model mockModel = Mockito.mock(Model.class);

        // Use reflection to obtain the internal model stack (named "modelStack" in the source)
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<Model> modelStack = (Deque<Model>) stackField.get(mic);

        // Record the initial state of the stack
        int initialSize = modelStack.size();

        // Act: push the mock model onto the context
        mic.pushModel(mockModel);

        // Assert: the stack size increased by one and the top element is the model we pushed
        assertEquals("Stack size should increase by one after pushModel", initialSize + 1, modelStack.size());
        assertSame("The model on top of the stack should be the one that was pushed", mockModel, modelStack.peek());
    }
}
