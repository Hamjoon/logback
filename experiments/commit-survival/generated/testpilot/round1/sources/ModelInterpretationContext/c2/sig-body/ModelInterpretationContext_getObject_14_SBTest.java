package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getObject(int)}.
 */
public class ModelInterpretationContext_getObject_14_SBTest {

    @Test
    public void testGetObject() {
        // Arrange: create a context and a model (both can be simple mocks)
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // The constructor used by Logback is (Context, Model)
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Push two distinct objects onto the internal stack
        String first = "firstObject";
        Integer second = 12345;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: verify that getObject returns the objects in the order they were pushed
        assertSame("Object at index 0 should be the first pushed object", first, mic.getObject(0));
        assertSame("Object at index 1 should be the second pushed object", second, mic.getObject(1));
    }
}
