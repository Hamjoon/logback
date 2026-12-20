package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.util.Stack;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getObjectStack()}.
 */
public class ModelInterpretationContext_getObjectStack_9_SBTest {

    @Test
    public void testGetObjectStack() {
        // Arrange: create a mock Context and a mock Model – the concrete
        // implementation of ModelInterpretationContext only needs these two
        // collaborators for construction.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: instantiate the class under test and retrieve the object stack.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);
        Stack<Object> stack = mic.getObjectStack();

        // Assert: the stack should be non‑null and initially empty.
        assertNotNull("Object stack must not be null", stack);
        assertTrue("Object stack should be empty on creation", stack.isEmpty());

        // Manipulate the stack directly and verify that the changes are reflected.
        String testElement = "test-element";
        stack.push(testElement);
        assertEquals("Stack size should be 1 after push", 1, stack.size());
        assertSame("Top element should be the one we pushed", testElement, stack.peek());

        // Clean up: pop the element and ensure the stack returns to empty.
        Object popped = stack.pop();
        assertSame("Popped element must be the same as pushed", testElement, popped);
        assertTrue("Stack should be empty after pop", stack.isEmpty());

        // Additionally, verify that subsequent calls to getObjectStack()
        // return the same Stack instance (i.e., the internal reference is not recreated).
        Stack<Object> secondReference = mic.getObjectStack();
        assertSame("Subsequent calls must return the same Stack instance", stack, secondReference);
    }
}
