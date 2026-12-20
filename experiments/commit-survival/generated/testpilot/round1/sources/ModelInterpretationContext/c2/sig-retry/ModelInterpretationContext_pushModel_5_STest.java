package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushModel_5_STest {

    @Test
    public void testPushModel() {
        // Create a mock Context required by the ModelInterpretationContext constructor
        Context mockContext = Mockito.mock(Context.class);
        // Create the context under test using the appropriate constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Verify the stack is initially empty (peekModel should return null)
        assertNull("Stack should be empty before any push", mic.peekModel());

        // Push the first mock model
        Model firstModel = Mockito.mock(Model.class);
        mic.pushModel(firstModel);

        // The top of the stack must now be the first model
        assertSame("peekModel should return the model that was just pushed", firstModel, mic.peekModel());

        // Push a second mock model
        Model secondModel = Mockito.mock(Model.class);
        mic.pushModel(secondModel);

        // The top of the stack must now be the second model (LIFO order)
        assertSame("After pushing a second model, peekModel should return the new top", secondModel, mic.peekModel());

        // Pop the top model and verify it is the second one
        Model popped = mic.popModel();
        assertSame("popModel should return the most recently pushed model", secondModel, popped);

        // After popping, the first model should be back on top
        assertSame("After popping, peekModel should return the previous model", firstModel, mic.peekModel());

        // Finally, pop the remaining model and ensure the stack is empty again
        assertSame("Popping the last model should return the first model", firstModel, mic.popModel());
        assertNull("Stack should be empty after popping all models", mic.peekModel());
    }
}
