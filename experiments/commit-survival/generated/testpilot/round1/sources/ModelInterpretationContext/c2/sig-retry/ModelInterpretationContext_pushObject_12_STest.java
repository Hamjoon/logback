package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushObject_12_STest {

    @Test
    public void testPushObject() {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        // The class does not have a no‑arg constructor; use the one that accepts a Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Verify the stack is initially empty
        assertEquals("Initial object stack size should be 0",
                0, mic.getObjectStack().size());

        // Act: push the first object
        String first = "firstObject";
        mic.pushObject(first);

        // Assert: the object is on top of the stack and size is 1
        assertEquals("Object stack size should be 1 after one push",
                1, mic.getObjectStack().size());
        assertSame("peekObject should return the object that was just pushed",
                first, mic.peekObject());

        // Act: push a second object
        Integer second = 42;
        mic.pushObject(second);

        // Assert: the new object is now on top and size is 2
        assertEquals("Object stack size should be 2 after two pushes",
                2, mic.getObjectStack().size());
        assertSame("peekObject should return the most recently pushed object",
                second, mic.peekObject());

        // Pop the top object and verify the stack returns to previous state
        Object popped = mic.popObject();
        assertSame("popObject should return the most recently pushed object",
                second, popped);
        assertEquals("Object stack size should be back to 1 after a pop",
                1, mic.getObjectStack().size());
        assertSame("After popping, peekObject should return the first object again",
                first, mic.peekObject());
    }
}
