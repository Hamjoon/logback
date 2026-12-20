package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_isObjectStackEmpty_10_STest {

    @Test
    public void testIsObjectStackEmpty() {
        // Arrange: create a ModelInterpretationContext with a simple Context implementation
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Initially the object stack must be empty
        assertTrue("Stack should be empty right after construction", mic.isObjectStackEmpty());

        // Act: push an object onto the stack
        String dummy = "dummyObject";
        mic.pushObject(dummy);

        // Assert: the stack is no longer empty
        assertFalse("Stack should not be empty after pushing an object", mic.isObjectStackEmpty());

        // Act: pop the object back off the stack
        Object popped = mic.popObject();

        // Verify that the popped object is the one we pushed
        assertEquals("Popped object should be the same as the one pushed", dummy, popped);

        // Finally, the stack should be empty again
        assertTrue("Stack should be empty after popping the only element", mic.isObjectStackEmpty());
    }
}
