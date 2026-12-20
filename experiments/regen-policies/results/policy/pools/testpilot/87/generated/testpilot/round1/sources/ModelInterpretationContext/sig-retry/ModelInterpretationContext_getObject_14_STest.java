package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getObject_14_STest {

    @Test
    public void testGetObject() {
        // Arrange – create a fresh interpretation context with a minimal Context implementation
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String first = "firstObject";
        Integer second = 12345;

        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert – verify that getObject returns the objects at the expected indices.
        assertSame("Object at index 0 should be the first pushed object", first, mic.getObject(0));
        assertSame("Object at index 1 should be the second pushed object", second, mic.getObject(1));

        // Act & Assert – requesting an index that is out of bounds must throw IndexOutOfBoundsException.
        try {
            mic.getObject(2);
            fail("Expected IndexOutOfBoundsException when accessing an index beyond the stack size");
        } catch (IndexOutOfBoundsException expected) {
            // expected path – test passes
        }
    }
}
