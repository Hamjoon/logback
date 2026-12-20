package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getTopModel_3_STest {

    @Test
    public void testGetTopModel() {
        // Arrange: create a mock Context (required by the constructor)
        Context mockContext = Mockito.mock(Context.class);

        // Create the ModelInterpretationContext under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Initially there is no model on the stack
        assertNull("Top model should be null before any push", mic.getTopModel());

        // Create a mock Model and push it onto the context
        Model firstModel = Mockito.mock(Model.class);
        mic.pushModel(firstModel);

        // The top model should now be the one we just pushed
        assertSame("Top model should be the first model after push", firstModel, mic.getTopModel());

        // Push a second model to verify stack behaviour
        Model secondModel = Mockito.mock(Model.class);
        mic.pushModel(secondModel);

        // The top model should now be the second one
        assertSame("Top model should be the second model after second push", secondModel, mic.getTopModel());

        // Pop the top model and verify that the previous model becomes the top
        mic.popModel();
        assertSame("Top model should revert to the first model after pop", firstModel, mic.getTopModel());

        // Pop the last model and verify that the stack is empty again
        mic.popModel();
        assertNull("Top model should be null after popping all models", mic.getTopModel());
    }
}
