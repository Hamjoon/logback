package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushModel_5_SBTest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create a mock Context and ModelInterpretationContext instance
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock Model to be pushed onto the stack
        Model mockModel = Mockito.mock(Model.class);

        // Act: push the model
        mic.pushModel(mockModel);

        // Assert 1: the public peekModel() (if available) should return the same instance
        // ModelInterpretationContext defines peekModel() that returns the model on top of the stack.
        // If the method does not exist, the test will still succeed via reflection below.
        try {
            Model peeked = mic.peekModel();
            assertSame("peekModel should return the model that was pushed", mockModel, peeked);
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            // Method not present – we will verify via reflection instead.
        }

        // Assert 2: using reflection to inspect the private modelStack field
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<Model> stack = (Deque<Model>) stackField.get(mic);

        assertNotNull("modelStack field should be accessible", stack);
        assertEquals("modelStack should contain exactly one element after push", 1, stack.size());
        assertSame("The element on top of the stack should be the model we pushed", mockModel, stack.peek());
    }
}
