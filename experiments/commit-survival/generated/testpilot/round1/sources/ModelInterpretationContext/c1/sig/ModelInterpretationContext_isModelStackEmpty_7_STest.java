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
        // Arrange: create a mock Context and a mock Model
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // The ModelInterpretationContext constructor expects a Context and a root Model
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Initially the model stack should be empty
        assertTrue("Model stack should be empty right after construction", mic.isModelStackEmpty());

        // Push a model onto the stack and verify the stack is no longer empty
        mic.pushModel(mockModel);
        assertFalse("Model stack should not be empty after a push", mic.isModelStackEmpty());

        // Pop the model and verify the stack is empty again
        mic.popModel();
        assertTrue("Model stack should be empty after popping the only element", mic.isModelStackEmpty());
    }
}
