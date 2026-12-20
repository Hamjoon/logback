package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getObject_14_SBTest {

    @Test
    public void testGetObject() {
        // Arrange: create a fresh context and push two distinct objects onto its stack
        Context context = new ContextBase();                     // <-- provide required Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        String first = "firstObject";
        Integer second = 123;

        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: verify that getObject returns the correct element for each valid index
        assertSame("Object at index 0 should be the first pushed object", first, mic.getObject(0));
        assertSame("Object at index 1 should be the second pushed object", second, mic.getObject(1));

        // Act & Assert: requesting an out‑of‑range index must throw IndexOutOfBoundsException
        try {
            mic.getObject(2);
            fail("Expected IndexOutOfBoundsException for index beyond stack size");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception – test passes
        }
    }
}
