package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an InsertFromJNDIModelHandler",
                handler instanceof InsertFromJNDIModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The field is named 'context' in the superclass; use reflection to access it.
        try {
            java.lang.reflect.Field ctxField = InsertFromJNDIModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("Handler should retain the supplied Context instance", mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify the stored Context via reflection: " + e);
        }
    }
}
