package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // <-- correct class in this Logback version
import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a real Context and a mocked InterpretationContext
        Context context = new ContextBase();
        InterpretationContext mic = Mockito.mock(InterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(context, mic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of AppenderModelHandler",
                handler instanceof AppenderModelHandler);

        // Verify that the private fields 'context' and 'mic' have been set correctly
        Field ctxField = AppenderModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object ctxValue = ctxField.get(handler);
        assertSame("Context field should reference the supplied context", context, ctxValue);

        Field micField = AppenderModelHandler.class.getDeclaredField("mic");
        micField.setAccessible(true);
        Object micValue = micField.get(handler);
        assertSame("InterpretationContext field should reference the supplied mic", mic, micValue);

        // Verify that the handler reports the correct model class via the private 'modelClass' field
        // (the public getModelClass() method is protected in this version of Logback)
        Field modelClassField = ModelHandlerBase.class.getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<AppenderModel> modelClass = (Class<AppenderModel>) modelClassField.get(handler);
        assertEquals("Handler should report AppenderModel as its model class",
                AppenderModel.class,
                modelClass);
    }
}
