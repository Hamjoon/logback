package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#isModelStackEmpty()}.
 */
public class ModelInterpretationContext_isModelStackEmpty_7_SBTest {

    @Test
    public void testIsModelStackEmpty() {
        // Arrange: create a mock Context (required by the constructor)
        Context mockContext = Mockito.mock(Context.class);

        // The class under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty right after construction", mic.isModelStackEmpty());

        // Act: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);

        // Assert: the stack is no longer empty
        assertFalse("Model stack should not be empty after a model is pushed", mic.isModelStackEmpty());

        // Clean‑up: pop the model and verify the stack is empty again
        mic.popModel();
        assertTrue("Model stack should be empty after the model is popped", mic.isModelStackEmpty());
    }
}
