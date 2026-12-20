package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#peekObject()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>peekObject returns the object that is on the top of the internal stack.</li>
 *   <li>The stack is not modified by the peek operation.</li>
 *   <li>Subsequent pop operations return the objects in LIFO order.</li>
 * </ul>
 */
public class ModelInterpretationContext_peekObject_11_STest {

    @Test
    public void testPeekObject() {
        // --------------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext and push two objects.
        // --------------------------------------------------------------------
        // Some versions of ModelInterpretationContext require a Context in the
        // constructor.  Using a mock Context works for both cases (default
        // constructor or Context‑accepting constructor) because the mock can be
        // passed to either constructor via reflection if needed.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic;
        try {
            // Try the constructor that accepts a Context.
            mic = new ModelInterpretationContext(mockContext);
        } catch (NoSuchMethodError | IllegalArgumentException e) {
            // Fallback to the no‑arg constructor if the above does not exist.
            mic = new ModelInterpretationContext();
        }

        String first = "firstObject";
        Integer second = 12345;

        // Push objects onto the internal stack.
        mic.pushObject(first);
        mic.pushObject(second);

        // --------------------------------------------------------------------
        // Act – peek at the top object without removing it.
        // --------------------------------------------------------------------
        Object peeked = mic.peekObject();

        // --------------------------------------------------------------------
        // Assert – the peeked object is the last one pushed and the stack is unchanged.
        // --------------------------------------------------------------------
        assertSame("peekObject should return the most recently pushed object", second, peeked);

        // The stack must remain intact: a subsequent pop should still return the same object.
        Object popped = mic.popObject();
        assertSame("pop after peek should return the same object that was peeked", second, popped);

        // The next pop should return the first object that was pushed.
        assertSame("second pop should return the first object pushed", first, mic.popObject());

        // Finally, the stack should be empty; peekObject should now return null.
        assertNull("peekObject on an empty stack should return null", mic.peekObject());
    }
}
