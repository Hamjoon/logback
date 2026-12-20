package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_peekObject_11_SBTest {

    @Test
    public void testPeekObject() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act & Assert: peek on an empty stack should return null
        assertNull("peekObject on an empty stack should return null", mic.peekObject());

        // Push two distinct objects onto the stack
        String first = "first";
        String second = "second";
        mic.pushObject(first);
        mic.pushObject(second);

        // The top of the stack should be the last pushed object
        Object peeked = mic.peekObject();
        assertEquals("peekObject should return the most recently pushed object", second, peeked);

        // peekObject must not remove the object; a subsequent pop should return the same object
        Object popped = mic.popObject();
        assertEquals("pop after peek should return the same object", second, popped);

        // After popping, the new top should be the first object
        assertEquals("peekObject after pop should return the previous object", first, mic.peekObject());
    }
}
