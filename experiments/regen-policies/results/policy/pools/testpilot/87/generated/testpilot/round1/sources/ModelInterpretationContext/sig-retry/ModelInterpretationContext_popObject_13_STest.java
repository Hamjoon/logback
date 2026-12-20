package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

public class ModelInterpretationContext_popObject_13_STest {

    @Test
    public void testPopObject() {
        // Arrange: create a minimal Context and a ModelInterpretationContext instance
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Push two distinct objects onto the internal stack
        String first = "firstObject";
        String second = "secondObject";
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: pop should return objects in LIFO order
        Object poppedFirst = mic.popObject();
        assertEquals("The most recently pushed object should be returned first", second, poppedFirst);

        Object poppedSecond = mic.popObject();
        assertEquals("The next pop should return the earlier object", first, poppedSecond);

        // After all objects are removed, popObject throws EmptyStackException
        assertThrows("popObject on an empty stack should throw EmptyStackException",
                EmptyStackException.class,
                mic::popObject);
    }
}
