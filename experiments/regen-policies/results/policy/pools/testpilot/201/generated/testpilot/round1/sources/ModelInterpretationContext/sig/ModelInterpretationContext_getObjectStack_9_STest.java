package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getObjectStack_9_STest {

    @Test
    public void testGetObjectStack() {
        // Arrange: create a minimal Context and a mock Model required by the constructor
        Context context = new ContextBase();
        Model model = org.mockito.Mockito.mock(Model.class);

        // Act: instantiate the class under test
        ModelInterpretationContext mic = new ModelInterpretationContext(context, model);

        // Verify that the object stack is non‑null and initially empty
        Stack<Object> stack = mic.getObjectStack();
        assertNotNull("Object stack should not be null", stack);
        assertTrue("Object stack should be empty initially", stack.isEmpty());

        // Verify that successive calls return the same Stack instance
        assertSame("Subsequent calls should return the same Stack instance", stack, mic.getObjectStack());

        // Push an element and verify stack behaviour
        Object payload = new Object();
        stack.push(payload);
        assertEquals("Stack size should be 1 after push", 1, stack.size());
        assertSame("Top element should be the payload we pushed", payload, stack.peek());
    }
}
