package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler must not be null and must be of the correct type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of SiftModelHandler", handler instanceof SiftModelHandler);

        // Use reflection to verify that the internal fields have been set correctly
        // 1. Verify that the context field points to the mockContext we passed
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object contextValue = contextField.get(handler);
        assertSame("Handler's context should be the one supplied", mockContext, contextValue);

        // 2. Verify that the model field is a SiftModel instance
        Field modelField = ModelHandlerBase.class.getDeclaredField("model");
        modelField.setAccessible(true);
        Object modelValue = modelField.get(handler);
        assertNotNull("Handler's model should not be null", modelValue);
        assertTrue("Handler's model should be a SiftModel", modelValue instanceof SiftModel);
    }
}
