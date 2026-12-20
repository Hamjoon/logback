package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImportModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler must be non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Handler should be an instance of ImportModelHandler",
                handler instanceof ImportModelHandler);

        // Further assert that the handler is configured for the ImportModel class.
        // ModelHandlerBase stores the model class in a protected field named "modelClass".
        // Use reflection to verify that field.
        Field modelClassField = ModelHandlerBase.class.getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        Class<? extends Model> modelClass = (Class<? extends Model>) modelClassField.get(handler);
        assertEquals("Handler should be configured for ImportModel",
                ImportModel.class, modelClass);
    }
}
