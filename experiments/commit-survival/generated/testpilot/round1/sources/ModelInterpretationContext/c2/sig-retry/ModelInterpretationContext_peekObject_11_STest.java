package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

public class ModelInterpretationContext_peekObject_11_STest {

    @Test
    public void testPeekObject() {
        // Arrange: create a context and a ModelInterpretationContext instance
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // The stack should be empty initially; peekObject must throw EmptyStackException
        assertThrows("peekObject on an empty stack should throw EmptyStackException",
                EmptyStackException.class,
                mic::peekObject);

        // Push two distinct objects onto the internal stack
        String first = "firstObject";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act: peek the top object without removing it
        Object peeked = mic.peekObject();

        // Assert: the peeked object is the last one pushed
        assertEquals("peekObject should return the most recently pushed object", second, peeked);

        // The stack must remain unchanged after peeking; pop should still return the same object
        Object popped = mic.popObject();
        assertEquals("popObject after peek should return the same object", second, popped);

        // Now the next object on the stack becomes the top
        Object nextPeek = mic.peekObject();
        assertEquals("After popping, peekObject should return the next object", first, nextPeek);
    }
}
