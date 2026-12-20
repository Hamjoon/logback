package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#isObjectStackEmpty()}.
 *
 * The test verifies that the object stack is empty on a freshly created
 * {@code ModelInterpretationContext}, becomes non‑empty after an object is
 * pushed, and returns to empty after the object is popped.
 */
public class ModelInterpretationContext_isObjectStackEmpty_10_STest {

    @Test
    public void testIsObjectStackEmpty() {
        // Arrange: create a ModelInterpretationContext with mocked dependencies.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // The stack should be empty right after construction.
        assertTrue("Stack should be empty after construction", mic.isObjectStackEmpty());

        // Act: push an object onto the stack.
        Object dummy = new Object();
        mic.pushObject(dummy);

        // The stack must now report non‑empty.
        assertFalse("Stack should not be empty after pushObject", mic.isObjectStackEmpty());

        // Act: pop the previously pushed object.
        Object popped = mic.popObject();

        // Verify that the popped object is the one we pushed.
        assertSame("Popped object should be the same as the one pushed", dummy, popped);

        // After popping, the stack must be empty again.
        assertTrue("Stack should be empty after popObject", mic.isObjectStackEmpty());
    }
}
