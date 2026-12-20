package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getObject_14_STest {

    @Test
    public void testGetObject() {
        // Arrange: create a ModelInterpretationContext with a simple Context and no Model
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context, (Model) null);

        // Act: push two distinct objects onto the internal object stack
        String firstObject = "first";
        Integer secondObject = 123;
        mic.pushObject(firstObject);
        mic.pushObject(secondObject);

        // Assert: verify that getObject returns the correct objects for valid indices
        assertEquals("Object at index 0 should be the first pushed object", firstObject, mic.getObject(0));
        assertEquals("Object at index 1 should be the second pushed object", secondObject, mic.getObject(1));

        // Assert: verify that an out‑of‑range index results in IndexOutOfBoundsException
        try {
            mic.getObject(2);
            fail("Expected IndexOutOfBoundsException for index 2, which is beyond the stack size");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception – test passes
        }
    }
}
