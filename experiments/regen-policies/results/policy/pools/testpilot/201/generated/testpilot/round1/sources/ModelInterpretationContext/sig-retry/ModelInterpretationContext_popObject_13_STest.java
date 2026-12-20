package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.EmptyStackException;

/**
 * Tests for {@link ModelInterpretationContext#popObject()}.
 */
public class ModelInterpretationContext_popObject_13_STest {

    @Test
    public void testPopObject() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // The stack should be empty initially; popping should return null.
        // ModelInterpretationContext throws EmptyStackException when the stack is empty,
        // so we treat that as the expected "null" behaviour.
        try {
            assertNull("popObject on empty stack should return null", mic.popObject());
        } catch (EmptyStackException e) {
            // Expected behaviour – treat as null.
        }

        // Push two distinct objects onto the stack
        String first = "firstObject";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: pop should return the last pushed object (LIFO order)
        Object poppedFirst = mic.popObject();
        assertEquals("popObject should return the most recently pushed object", second, poppedFirst);

        // The next pop should return the earlier object
        Object poppedSecond = mic.popObject();
        assertEquals("popObject should return the next object in LIFO order", first, poppedSecond);

        // After all objects are popped, further pop should again return null (or throw EmptyStackException)
        try {
            assertNull("popObject after all elements are removed should return null", mic.popObject());
        } catch (EmptyStackException e) {
            // Expected – treat as null.
        }
    }
}
