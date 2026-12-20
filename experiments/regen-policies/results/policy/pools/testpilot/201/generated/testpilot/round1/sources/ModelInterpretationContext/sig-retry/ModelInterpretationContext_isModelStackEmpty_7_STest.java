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
        // Arrange: create a mock Context (required by the constructor)
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty right after construction", mic.isModelStackEmpty());

        // Act: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);

        // The stack should now report non‑empty
        assertFalse("Model stack should not be empty after a push", mic.isModelStackEmpty());

        // Act: pop the model back off
        Model popped = mic.popModel();
        assertSame("Popped model should be the same instance that was pushed", mockModel, popped);

        // After popping, the stack must be empty again
        assertTrue("Model stack should be empty after popping the only element", mic.isModelStackEmpty());
    }
}
