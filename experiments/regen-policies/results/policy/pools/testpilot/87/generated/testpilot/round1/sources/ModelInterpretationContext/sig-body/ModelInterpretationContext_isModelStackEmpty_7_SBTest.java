package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isModelStackEmpty_7_SBTest {

    @Test
    public void testIsModelStackEmpty() throws Exception {
        // Arrange: create a fresh ModelInterpretationContext with a simple Context implementation
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // The model stack should be empty right after construction
        assertTrue("Model stack should be empty initially", mic.isModelStackEmpty());

        // Use reflection to obtain the private 'modelStack' field
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<Model> modelStack = (Deque<Model>) stackField.get(mic);

        // Act: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        modelStack.push(mockModel);

        // Assert: the stack is no longer empty
        assertFalse("Model stack should not be empty after a push", mic.isModelStackEmpty());

        // Act: pop the model off the stack
        modelStack.pop();

        // Assert: the stack is empty again
        assertTrue("Model stack should be empty after popping the only element", mic.isModelStackEmpty());
    }
}
