package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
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
        // Arrange: create a context and the interpretation context under test
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty initially", mic.isModelStackEmpty());

        // Act: push a mock model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);

        // The stack should now report non‑empty
        assertFalse("Model stack should not be empty after a push", mic.isModelStackEmpty());

        // Act: pop the model off the stack
        mic.popModel();

        // The stack should be empty again
        assertTrue("Model stack should be empty after pop", mic.isModelStackEmpty());
    }
}
