package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ModelInterpretationContext_getObject_14_SBTest {

    @Test
    public void testGetObject() {
        // Arrange: create a mock Context and Model, then a ModelInterpretationContext instance
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Act: push two distinct objects onto the internal stack
        String first = "firstObject";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Assert: verify that getObject returns the correct objects for valid indices
        assertEquals("Object at index 0 should be the first pushed object", first, mic.getObject(0));
        assertEquals("Object at index 1 should be the second pushed object", second, mic.getObject(1));

        // Assert: verify that an out‑of‑bounds index throws IndexOutOfBoundsException
        try {
            mic.getObject(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException e) {
            // expected exception
        }
    }
}
