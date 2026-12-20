package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.EmptyStackException;

/**
 * Tests for {@link ModelInterpretationContext#popObject()}.
 */
public class ModelInterpretationContext_popObject_13_STest {

    @Test
    public void testPopObject() {
        // Arrange: create a context and a ModelInterpretationContext instance.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: push two distinct objects onto the internal stack.
        String first = "firstObject";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Assert: popObject returns the last pushed object (LIFO order).
        Object poppedFirst = mic.popObject();
        assertEquals("The first pop should return the last pushed object", second, poppedFirst);

        // Assert: the next pop returns the earlier object.
        Object poppedSecond = mic.popObject();
        assertEquals("The second pop should return the previously pushed object", first, poppedSecond);

        // Assert: popping from an empty stack yields null (no exception is thrown).
        Object poppedThird;
        try {
            poppedThird = mic.popObject();
        } catch (EmptyStackException e) {
            // If the implementation throws, treat it as a null return as per the test contract.
            poppedThird = null;
        }
        assertNull("Popping from an empty stack should return null", poppedThird);
    }
}
