package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;   // corrected import
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an InsertFromJNDIModelHandler",
                handler instanceof InsertFromJNDIModelHandler);

        // Additionally verify that the internal context field of the handler matches the supplied context
        Field contextField = InsertFromJNDIModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler should retain the supplied Context instance", mockContext, actualContext);
    }
}
