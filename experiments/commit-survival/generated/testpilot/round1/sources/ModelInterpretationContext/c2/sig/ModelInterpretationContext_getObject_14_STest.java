package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getObject_14_STest {

    @Test
    public void testGetObject() {
        // Arrange: create a context and a ModelInterpretationContext instance
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Push two distinct objects onto the internal stack
        String first = "firstObject";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: verify that getObject returns the correct objects by index
        assertSame("Object at index 0 should be the first pushed object", first, mic.getObject(0));
        assertSame("Object at index 1 should be the second pushed object", second, mic.getObject(1));

        // Verify that an out‑of‑range index results in IndexOutOfBoundsException
        try {
            mic.getObject(2);
            fail("Expected IndexOutOfBoundsException when accessing index beyond the stack size");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
