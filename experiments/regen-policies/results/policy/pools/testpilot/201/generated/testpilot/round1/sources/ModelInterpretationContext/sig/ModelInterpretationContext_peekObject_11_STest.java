package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#peekObject()}.
 */
public class ModelInterpretationContext_peekObject_11_STest {

    @Test
    public void testPeekObject() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Initially the stack is empty – peekObject should return null
        assertNull("peekObject() should return null when the stack is empty", mic.peekObject());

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

        // Pop the last object and verify the stack is empty again
        mic.popObject();
        assertNull("peekObject() should return null after all objects have been popped",
                mic.peekObject());
    }
}
