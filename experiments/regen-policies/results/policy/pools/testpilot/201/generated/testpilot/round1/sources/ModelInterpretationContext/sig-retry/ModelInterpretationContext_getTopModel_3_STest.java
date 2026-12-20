package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getTopModel_3_STest {

    @Test
    public void testGetTopModel() {
        // Create a mock Context required by the ModelInterpretationContext constructor
        Context mockContext = Mockito.mock(Context.class);

        // Create a fresh interpretation context using the mock Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Initially there is no model on the stack
        assertNull("Top model should be null before any push", mic.getTopModel());

        // Push a mock model onto the context
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);

        // The top model should now be the one we just pushed
        assertSame("Top model should be the model that was pushed", mockModel, mic.getTopModel());

        // Pop the model and verify the stack is empty again
        mic.popModel();
        assertNull("Top model should be null after popping the only model", mic.getTopModel());
    }
}
