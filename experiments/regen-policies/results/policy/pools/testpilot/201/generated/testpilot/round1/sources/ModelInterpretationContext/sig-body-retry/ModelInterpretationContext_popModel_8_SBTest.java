package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_popModel_8_SBTest {

    @Test
    public void testPopModel() throws Exception {
        // Create a minimal Context required by the ModelInterpretationContext constructor
        Context context = new ContextBase();

        // Create the context under test using the appropriate constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Prepare a mock Model to be placed on the internal stack
        Model mockModel = Mockito.mock(Model.class);

        // Access the private 'modelStack' field via reflection
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(mic);

        // Push the mock model onto the stack so that popModel() has something to return
        modelStack.push(mockModel);
        assertEquals("Pre‑condition: stack should contain one element", 1, modelStack.size());

        // Invoke the method under test
        Model poppedModel = mic.popModel();

        // Verify that the returned model is the one we pushed
        assertSame("popModel should return the model that was on top of the stack", mockModel, poppedModel);

        // Verify that the stack is now empty (the element was removed)
        assertEquals("After popModel the stack should be empty", 0, modelStack.size());
    }
}
