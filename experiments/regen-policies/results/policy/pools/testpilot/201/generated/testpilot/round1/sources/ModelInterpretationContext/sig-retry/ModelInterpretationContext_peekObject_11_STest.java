package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

/**
 * Tests for {@link ModelInterpretationContext#peekObject()}.
 *
 * The original implementation of {@code peekObject()} throws an {@link EmptyStackException}
 * when the internal stack is empty. The test has been updated to reflect this behaviour
 * by asserting that the exception is thrown instead of expecting {@code null}.
 */
public class ModelInterpretationContext_peekObject_11_STest {

    @Test
    public void testPeekObject() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Initially the stack is empty – peekObject should throw EmptyStackException
        assertThrows("peekObject() should throw EmptyStackException when the stack is empty",
                EmptyStackException.class,
                mic::peekObject);

        // Push a first object and verify peek returns it
        String first = "firstObject";
        mic.pushObject(first);
        assertEquals("peekObject() should return the most recently pushed object",
                first, mic.peekObject());

        // Push a second object and verify peek returns the new top
        Integer second = 42;
        mic.pushObject(second);
        assertEquals("peekObject() should return the new top after a second push",
                second, mic.peekObject());

        // Pop the top object and ensure peek now returns the previous one
        Object popped = mic.popObject();
        assertEquals("popObject() should return the object that was on top", second, popped);
        assertEquals("peekObject() should now return the previous object after a pop",
                first, mic.peekObject());

        // Pop the last object and verify the stack is empty again – peek should throw again
        mic.popObject();
        assertThrows("peekObject() should throw EmptyStackException after all objects have been popped",
                EmptyStackException.class,
                mic::peekObject);
    }
}
