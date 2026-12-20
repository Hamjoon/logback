package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#isObjectStackEmpty()}.
 */
public class ModelInterpretationContext_isObjectStackEmpty_10_SBTest {

    @Test
    public void testIsObjectStackEmpty() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // The object stack should be empty right after construction
        assertTrue("Stack must be empty immediately after construction",
                mic.isObjectStackEmpty());

        // Act: push an object onto the stack
        String testObject = "testObject";
        mic.pushObject(testObject);

        // The stack must now report non‑empty
        assertFalse("Stack must report non‑empty after a push",
                mic.isObjectStackEmpty());

        // Clean‑up: pop the object we just pushed
        Object popped = mic.popObject();
        assertEquals("Popped object must be the one that was pushed", testObject, popped);

        // After popping, the stack should be empty again
        assertTrue("Stack must be empty after popping the only element",
                mic.isObjectStackEmpty());
    }
}
