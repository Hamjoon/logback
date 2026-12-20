package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isObjectStackEmpty_10_STest {

    @Test
    public void testIsObjectStackEmpty() {
        // Arrange: create a minimal Context and a ModelInterpretationContext instance
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // The object stack should be empty right after construction
        assertTrue("Stack should be empty initially", mic.isObjectStackEmpty());

        // Act: push an object onto the stack
        String dummy = "dummyObject";
        mic.pushObject(dummy);

        // The stack must now report non‑empty
        assertFalse("Stack should not be empty after push", mic.isObjectStackEmpty());

        // Act: pop the object back off the stack
        Object popped = mic.popObject();

        // Verify that the popped object is the one we pushed
        assertEquals("Popped object should be the same as pushed", dummy, popped);

        // After popping, the stack should be empty again
        assertTrue("Stack should be empty after pop", mic.isObjectStackEmpty());
    }
}
