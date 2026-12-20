package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.EmptyStackException;

/**
 * Tests for {@link ModelInterpretationContext#popObject()}.
 */
public class ModelInterpretationContext_popObject_13_SBTest {

    @Test
    public void testPopObject() {
        // Arrange: create a context and a ModelInterpretationContext instance
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Push two distinct objects onto the internal stack
        String first = "firstObject";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: pop should return the most‑recently pushed object (LIFO)
        Object poppedFirst = mic.popObject();
        assertEquals("popObject should return the last pushed object", second, poppedFirst);

        Object poppedSecond = mic.popObject();
        assertEquals("popObject should return the next object after the first pop", first, poppedSecond);

        // The stack is now empty – a further pop should throw EmptyStackException
        try {
            mic.popObject();
            fail("Expected EmptyStackException when popping from an empty stack");
        } catch (EmptyStackException expected) {
            // expected behaviour
        }
    }
}
