package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InsertFromJNDIModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class InsertFromJNDIModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase baseHandler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockMic);
        assertNotNull("makeInstance should not return null", baseHandler);

        // The concrete handler returned by makeInstance must be an InsertFromJNDIModelHandler
        assertTrue("Returned handler should be an InsertFromJNDIModelHandler",
                baseHandler instanceof InsertFromJNDIModelHandler);
        InsertFromJNDIModelHandler handler = (InsertFromJNDIModelHandler) baseHandler;

        // Assert: the handler must be able to report the model class it handles
        Class<? extends Model> modelClass = handler.getModelClass();
        assertEquals("Handler should handle InsertFromJNDIModel",
                InsertFromJNDIModel.class, modelClass);
    }
}
