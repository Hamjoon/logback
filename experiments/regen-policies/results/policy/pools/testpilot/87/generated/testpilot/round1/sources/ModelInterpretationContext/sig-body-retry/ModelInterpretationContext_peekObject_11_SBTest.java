package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#peekObject()}.
 */
public class ModelInterpretationContext_peekObject_11_SBTest {

    @Test
    public void testPeekObject() {
        // Arrange: create a minimal context and a mocked model, then instantiate the interpretation context.
        ContextBase context = new ContextBase();
        Model model = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(context, model);

        // Act & Assert: peek on an empty stack should return null (implementation‑defined, but safe to check).
        assertNull("peekObject() on an empty stack should return null", mic.peekObject());

        // Push first object and verify peek returns it without removing.
        String first = "firstObject";
        mic.pushObject(first);
        assertEquals("peekObject() should return the only object on the stack", first, mic.peekObject());
        assertEquals("Stack size should be 1 after one push", 1, mic.getObjectStack().size());

        // Push second object and verify peek returns the most recent one.
        String second = "secondObject";
        mic.pushObject(second);
        assertEquals("peekObject() should return the topmost object after second push", second, mic.peekObject());
        assertEquals("Stack size should be 2 after two pushes", 2, mic.getObjectStack().size());

        // Ensure that peek does not modify the stack (pop should still return the second object).
        Object popped = mic.popObject();
        assertEquals("popObject() should return the same object that peekObject() returned", second, popped);
        assertEquals("After popping, peekObject() should now return the first object", first, mic.peekObject());
        assertEquals("Stack size should be 1 after one pop", 1, mic.getObjectStack().size());
    }
}
