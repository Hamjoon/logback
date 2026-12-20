package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getObject_14_STest {

    @Test
    public void testGetObject() {
        // Arrange: create a fresh interpretation context and push two distinct objects.
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());
        String first = "firstObject";
        Integer second = 42;

        mic.pushObject(first);   // depth 0 (bottom)
        mic.pushObject(second);  // depth 1 (top)

        // Act & Assert: verify that getObject returns the correct element for each depth.
        // In ModelInterpretationContext a depth of 0 refers to the *bottom* of the stack,
        // i.e. the first object that was pushed.
        assertEquals("The object at depth 0 (bottom) should be the first pushed value",
                first, mic.getObject(0));
        assertEquals("The object at depth 1 (top) should be the last pushed value",
                second, mic.getObject(1));

        // Verify that requesting an out‑of‑range index results in an IndexOutOfBoundsException.
        try {
            mic.getObject(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException e) {
            // expected path
        }

        try {
            mic.getObject(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected path
        }
    }
}
