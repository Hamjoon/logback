package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#popObject()}.
 */
public class ModelInterpretationContext_popObject_13_SBTest {

    @Test
    public void testPopObject() {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Push two distinct objects onto the internal stack
        String first = "firstObject";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: pop should return the last pushed object (LIFO order)
        Object poppedFirst = mic.popObject();
        assertEquals("The first pop should return the last pushed object", second, poppedFirst);

        Object poppedSecond = mic.popObject();
        assertEquals("The second pop should return the first pushed object", first, poppedSecond);

        // The stack is now empty; a further pop should throw EmptyStackException
        try {
            mic.popObject();
            fail("Expected java.util.EmptyStackException when popping from an empty stack");
        } catch (java.util.EmptyStackException expected) {
            // Expected exception – test passes
        }
    }
}
