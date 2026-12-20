package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SerializeModelModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler must not be null
        assertNotNull("makeInstance should not return null", handler);

        // Assert: the handler must be an instance of SerializeModelModelHandler
        assertTrue("Handler should be a SerializeModelModelHandler",
                handler instanceof SerializeModelModelHandler);

        // Using reflection, verify that the handler holds the supplied Context
        Field contextField = handler.getClass().getSuperclass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler should store the supplied Context", mockContext, storedContext);

        // Using reflection, verify that the handler's model is a SerializeModelModel
        Field modelField = handler.getClass().getDeclaredField("model");
        modelField.setAccessible(true);
        Object storedModel = modelField.get(handler);
        assertNotNull("Handler should have a non‑null model", storedModel);
        assertTrue("Model should be a SerializeModelModel",
                storedModel instanceof SerializeModelModel);
    }
}
