package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // <-- corrected import
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderRefModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        InterpretationContext mockIc = Mockito.mock(InterpretationContext.class); // <-- use the corrected type

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockIc);

        // Assert: a non‑null handler of the expected concrete type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertEquals("Handler should be an instance of AppenderRefModelHandler",
                AppenderRefModelHandler.class, handler.getClass());

        // Use reflection to verify that the internal fields were correctly initialised
        // (ModelHandlerBase stores the Context and InterpretationContext)
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The stored Context should be the one supplied to makeInstance",
                mockContext, actualContext);

        Field icField = ModelHandlerBase.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object actualIc = icField.get(handler);
        assertSame("The stored InterpretationContext should be the one supplied to makeInstance",
                mockIc, actualIc);

        // Optional sanity check: the handler should report the model class it handles
        // (AppenderRefModelHandler inherits this behaviour from ModelHandlerBase)
        // If the method is not present, the test will simply ignore it.
        try {
            java.lang.reflect.Method getModelClassMethod = handler.getClass()
                    .getMethod("getModelClass");
            Object modelClass = getModelClassMethod.invoke(handler);
            assertEquals("Handler should handle AppenderRefModel",
                    AppenderRefModel.class, modelClass);
        } catch (NoSuchMethodException ignored) {
            // The method is not part of the public API in this version – nothing to assert.
        }
    }
}
