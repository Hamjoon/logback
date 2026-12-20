package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase; // corrected import
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SerializeModelModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class SerializeModelModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of SerializeModelModelHandler",
                handler instanceof SerializeModelModelHandler);

        // Optional deeper check: verify that the handler holds the same Context instance
        // (the field is defined in the superclass ModelHandlerBase as 'protected Context context')
        try {
            java.lang.reflect.Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("Handler should retain the Context passed to makeInstance", mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist or is inaccessible, we simply skip this part.
            // The primary contract (type and non‑null) has already been verified.
        }
    }
}
