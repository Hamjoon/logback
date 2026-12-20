package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ImportModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockMic);

        // Assert: basic contract checks
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ImportModelHandler",
                handler instanceof ImportModelHandler);

        // The handler should retain the supplied Context
        assertSame("Handler should store the supplied Context",
                mockContext, handler.getContext());

        // The handler should be configured to handle ImportModel elements.
        // ModelHandlerBase does not expose a public getter for the model class,
        // so we verify via reflection.
        try {
            java.lang.reflect.Field modelClassField = ModelHandlerBase.class.getDeclaredField("modelClass");
            modelClassField.setAccessible(true);
            Class<?> modelClass = (Class<?>) modelClassField.get(handler);
            assertEquals("Handler should be configured for ImportModel",
                    ImportModel.class, modelClass);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify the modelClass field via reflection: " + e.getMessage());
        }
    }
}
