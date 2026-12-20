package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#isObjectStackEmpty()}.
 */
public class ModelInterpretationContext_isObjectStackEmpty_10_STest {

    @Test
    public void testIsObjectStackEmpty() {
        // Arrange: create a real ModelInterpretationContext with minimal required collaborators.
        ContextBase context = new ContextBase();
        Model model = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(context, model);

        // The object stack should be empty right after construction.
        assertTrue("Object stack must be empty after construction", mic.isObjectStackEmpty());

        // Act: push an object onto the stack.
        String dummyObject = "dummy";
        mic.pushObject(dummyObject);

        // The stack is no longer empty.
        assertFalse("Object stack must not be empty after pushObject", mic.isObjectStackEmpty());

        // Act: pop the object we just pushed.
        Object popped = mic.popObject();

        // Verify that the popped object is the one we pushed.
        assertEquals("Popped object should be the same as the one pushed", dummyObject, popped);

        // After popping, the stack should be empty again.
        assertTrue("Object stack must be empty after popObject", mic.isObjectStackEmpty());
    }
}
