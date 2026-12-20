package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#popObject()}.
 */
public class ModelInterpretationContext_popObject_13_STest {

    @Test
    public void testPopObject() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Push two distinct objects onto the internal stack
        String first = "firstObject";
        Integer second = 12345;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: pop should return the objects in LIFO order
        Object poppedFirst = mic.popObject();
        assertEquals("The most recently pushed object should be returned first", second, poppedFirst);

        Object poppedSecond = mic.popObject();
        assertEquals("The next pop should return the earlier object", first, poppedSecond);

        // The stack is now empty; further pop should yield null
        Object poppedThird = mic.popObject();
        assertNull("Popping an empty stack should return null", poppedThird);
    }
}
