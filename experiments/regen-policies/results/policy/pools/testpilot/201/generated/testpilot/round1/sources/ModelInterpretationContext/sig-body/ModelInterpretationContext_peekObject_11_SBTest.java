package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#peekObject()}.
 */
public class ModelInterpretationContext_peekObject_11_SBTest {

    @Test
    public void testPeekObject() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act & Assert: when the stack is empty, peekObject should return null (or throw)
        // The concrete implementation of ModelInterpretationContext uses a java.util.Stack,
        // whose peek() throws EmptyStackException on an empty stack.
        // To keep the test robust we verify the expected behaviour by catching the exception.
        try {
            mic.peekObject();
            fail("Expected EmptyStackException when peeking an empty stack");
        } catch (java.util.EmptyStackException expected) {
            // expected path
        }

        // Push first object and verify peek returns it
        String first = "firstObject";
        mic.pushObject(first);
        assertSame("peekObject should return the object that was just pushed",
                first, mic.peekObject());

        // Push a second object and verify peek returns the new top
        Integer second = 42;
        mic.pushObject(second);
        assertSame("peekObject should return the most recently pushed object",
                second, mic.peekObject());

        // Pop the top and verify peek now returns the previous object
        assertSame("popObject should return the top object", second, mic.popObject());
        assertSame("After popping, peekObject should return the remaining top object",
                first, mic.peekObject());
    }
}
