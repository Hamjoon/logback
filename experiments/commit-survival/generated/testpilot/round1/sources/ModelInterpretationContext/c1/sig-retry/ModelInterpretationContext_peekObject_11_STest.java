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
        // Mock the Context required by the constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Create the context under test using the available constructor.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // 1. When the stack is empty, peekObject should return null.
        assertNull("peekObject() should return null on an empty stack", mic.peekObject());

        // 2. Push a single object and verify peek returns it without removing.
        String first = "firstObject";
        mic.pushObject(first);
        assertEquals("peekObject() should return the only element on the stack", first, mic.peekObject());

        // 3. Push a second object; peek should now return the most‑recently pushed object.
        Integer second = 42;
        mic.pushObject(second);
        assertEquals("peekObject() should return the top of the stack", second, mic.peekObject());

        // 4. Ensure peek does not modify the stack: pop should still return the same top element.
        Object popped = mic.popObject();
        assertEquals("popObject() should return the element that peekObject() previously observed", second, popped);
        assertEquals("After popping the top, peekObject() should now return the previous element", first, mic.peekObject());

        // 5. Clean up the remaining element and verify the stack is empty again.
        mic.popObject(); // removes 'first'
        assertNull("peekObject() should return null after all elements are removed", mic.peekObject());
    }
}
