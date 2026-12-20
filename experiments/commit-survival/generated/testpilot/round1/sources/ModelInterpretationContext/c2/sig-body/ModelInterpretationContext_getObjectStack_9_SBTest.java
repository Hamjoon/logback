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
        Stack<Object> stackFirst = mic.getObjectStack();

        // Assert: the stack is non‑null and initially empty
        assertNotNull("Object stack should not be null", stackFirst);
        assertTrue("Object stack should be empty initially", stackFirst.isEmpty());

        // Act: modify the returned stack
        String testElement = "testElement";
        stackFirst.push(testElement);

        // Retrieve the stack again
        Stack<Object> stackSecond = mic.getObjectStack();

        // Assert: both references point to the same instance and contain the pushed element
        assertSame("Subsequent calls should return the same Stack instance", stackFirst, stackSecond);
        assertEquals("Stack size should reflect the pushed element", 1, stackSecond.size());
        assertEquals("The element on the stack should be the one that was pushed", testElement, stackSecond.peek());
    }
}
