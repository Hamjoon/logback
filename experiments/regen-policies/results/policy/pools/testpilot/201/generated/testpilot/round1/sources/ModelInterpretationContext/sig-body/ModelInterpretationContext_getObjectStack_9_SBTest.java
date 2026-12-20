package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getObjectStack_9_SBTest {

    @Test
    public void testGetObjectStack() {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Act: retrieve the object stack
        Stack<Object> stack = mic.getObjectStack();

        // Assert: the stack should be non‑null and initially empty
        assertNotNull("Object stack should not be null", stack);
        assertTrue("Object stack should be empty initially", stack.isEmpty());

        // Act: push an element onto the stack
        String testElement = "testElement";
        stack.push(testElement);

        // Assert: the stack now contains the element
        assertEquals("Stack size should be 1 after push", 1, stack.size());
        assertSame("The element on top of the stack should be the one we pushed",
                testElement, stack.peek());
    }
}
