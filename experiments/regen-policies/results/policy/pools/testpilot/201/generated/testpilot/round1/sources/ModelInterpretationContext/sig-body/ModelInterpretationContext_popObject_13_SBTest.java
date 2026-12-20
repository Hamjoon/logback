package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_popObject_13_SBTest {

    @Test
    public void testPopObject() {
        // Arrange: create a context and a ModelInterpretationContext instance
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Push two distinct objects onto the internal stack
        String first = "first";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: pop should return the last pushed object (LIFO order)
        Object poppedFirst = mic.popObject();
        assertEquals("The first pop should return the last pushed object", second, poppedFirst);

        // The next pop should return the remaining object
        Object poppedSecond = mic.popObject();
        assertEquals("The second pop should return the remaining object", first, poppedSecond);

        // After all objects are removed, further pop should throw EmptyStackException
        try {
            mic.popObject();
            fail("Expected java.util.EmptyStackException when popping from an empty stack");
        } catch (java.util.EmptyStackException expected) {
            // Expected exception – test passes
        }
    }
}
