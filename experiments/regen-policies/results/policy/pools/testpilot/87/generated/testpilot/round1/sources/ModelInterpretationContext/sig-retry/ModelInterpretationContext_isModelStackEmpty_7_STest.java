package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#isModelStackEmpty()}.
 */
public class ModelInterpretationContext_isModelStackEmpty_7_STest {

    @Test
    public void testIsModelStackEmpty() {
        // Create a mock Context required by the ModelInterpretationContext constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Create a fresh interpretation context using the mock Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Initially the model stack must be empty.
        assertTrue("Model stack should be empty initially", mic.isModelStackEmpty());

        // Push a dummy model onto the stack.
        Model dummyModel = Mockito.mock(Model.class);
        mic.pushModel(dummyModel);

        // After pushing, the stack must no longer be empty.
        assertFalse("Model stack should not be empty after a push", mic.isModelStackEmpty());

        // Pop the model we just pushed.
        Model popped = mic.popModel();

        // The popped model should be the same instance we pushed.
        assertSame("Popped model should be the same as the one pushed", dummyModel, popped);

        // After popping, the stack must be empty again.
        assertTrue("Model stack should be empty after popping the only element", mic.isModelStackEmpty());
    }
}
