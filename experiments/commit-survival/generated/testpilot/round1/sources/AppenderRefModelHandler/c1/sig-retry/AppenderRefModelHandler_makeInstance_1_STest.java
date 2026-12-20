package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderRefModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act – invoke the static factory method
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);

        // Assert – basic sanity checks
        assertNotNull("makeInstance must not return null", handler);
        assertTrue("Returned handler must be an AppenderRefModelHandler",
                handler instanceof AppenderRefModelHandler);

        // The handler should be configured for the correct model class.
        // AppenderRefModelHandler does not expose getModelClass() publicly, so we inspect the
        // protected field defined in ModelHandlerBase via reflection.
        Field modelClassField = ModelHandlerBase.class.getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        Class<?> actualModelClass = (Class<?>) modelClassField.get(handler);
        assertEquals("Handler must be configured for AppenderRefModel",
                AppenderRefModel.class,
                actualModelClass);

        // Verify that the internal fields were set to the supplied arguments.
        // These fields are protected in ModelHandlerBase, so we reach them via reflection.
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field must be the same instance passed to makeInstance",
                mockContext, actualContext);

        Field micField = ModelHandlerBase.class.getDeclaredField("interpretationContext");
        micField.setAccessible(true);
        Object actualMic = micField.get(handler);
        assertSame("ModelInterpretationContext field must be the same instance passed to makeInstance",
                mockMic, actualMic);
    }
}
