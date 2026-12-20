package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.util.Stack;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getObjectStack()}.
 */
public class ModelInterpretationContext_getObjectStack_9_STest {

    @Test
    public void testGetObjectStack() {
        // Arrange: create a minimal context and a mocked model
        Context context = new ContextBase();
        Model model = Mockito.mock(Model.class);

        // Act: instantiate the interpretation context and retrieve the stack
        ModelInterpretationContext mic = new ModelInterpretationContext(context, model);
        Stack<Object> stack = mic.getObjectStack();

        // Assert: the stack is non‑null and initially empty
        assertNotNull("Object stack should not be null", stack);
        assertTrue("Object stack should be empty initially", stack.isEmpty());

        // Manipulate the stack to ensure it behaves like a normal java.util.Stack
        String testElement = "testElement";
        stack.push(testElement);

        assertEquals("Stack size should be 1 after push", 1, stack.size());
        assertSame("Top element should be the one we pushed", testElement, stack.peek());
        assertEquals("Popped element should be the same as pushed", testElement, stack.pop());
        assertTrue("Stack should be empty after pop", stack.isEmpty());
    }
}
