package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import java.util.Stack;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getObjectStack_9_STest {

    @Test
    public void testGetObjectStack() {
        // Arrange: create a minimal Logback environment required by ModelInterpretationContext
        Context context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        ModelInterpretationContext mic = new ModelInterpretationContext(configurator);

        // Act: obtain the object stack
        Stack<Object> stack = mic.getObjectStack();

        // Assert: the stack should be non‑null and initially empty
        assertNotNull("Object stack should not be null", stack);
        assertTrue("Object stack should be empty initially", stack.isEmpty());

        // Push an element and verify the stack reflects the change
        String element = "testElement";
        stack.push(element);
        assertEquals("Stack size should be 1 after push", 1, stack.size());
        assertEquals("Top element should be the one just pushed", element, stack.peek());

        // Pop the element and verify the stack is empty again
        Object popped = stack.pop();
        assertEquals("Popped element should be the one that was pushed", element, popped);
        assertTrue("Stack should be empty after pop", stack.isEmpty());
    }
}
