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
        // Arrange: create a mock Context and the object under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to obtain the private modelStack field
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<Model> modelStack = (Deque<Model>) stackField.get(mic);

        // Verify the stack is initially empty
        assertEquals("Model stack should be empty before push", 0, modelStack.size());

        // Act: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);

        // Assert: the stack now contains exactly the pushed model at the top
        assertEquals("Model stack should contain one element after push", 1, modelStack.size());
        assertSame("The model on top of the stack should be the one that was pushed",
                mockModel, modelStack.peek());
    }
}
