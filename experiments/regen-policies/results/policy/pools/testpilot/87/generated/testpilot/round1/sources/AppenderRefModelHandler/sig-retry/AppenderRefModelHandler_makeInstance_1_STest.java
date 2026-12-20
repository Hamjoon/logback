package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit test for {@link AppenderRefModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class AppenderRefModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock Context and ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler is correctly created
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of AppenderRefModelHandler",
                handler instanceof AppenderRefModelHandler);

        // The handler should report the correct model class it handles
        try {
            // Prefer a public getModelClass() method if it exists
            java.lang.reflect.Method method = handler.getClass().getMethod("getModelClass");
            Object modelClass = method.invoke(handler);
            assertEquals("Handler should handle AppenderRefModel",
                    AppenderRefModel.class, modelClass);
        } catch (NoSuchMethodException e) {
            // Fall back to a private field named 'modelClass'
            try {
                java.lang.reflect.Field field = handler.getClass().getDeclaredField("modelClass");
                field.setAccessible(true);
                Object modelClass = field.get(handler);
                assertEquals("Handler should handle AppenderRefModel",
                        AppenderRefModel.class, modelClass);
            } catch (NoSuchFieldException | IllegalAccessException ex) {
                fail("Unable to verify the model class handled by the handler: " + ex);
            }
        } catch (Exception e) {
            fail("Unexpected exception while checking model class: " + e);
        }

        // Verify that the handler retained the supplied Context and ModelInterpretationContext
        // (using reflection because the fields are private)
        try {
            java.lang.reflect.Field ctxField = AppenderRefModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object ctxValue = ctxField.get(handler);
            assertSame("Context should be the one supplied to makeInstance", mockContext, ctxValue);

            java.lang.reflect.Field micField = AppenderRefModelHandler.class.getDeclaredField("interpretationContext");
            micField.setAccessible(true);
            Object micValue = micField.get(handler);
            assertSame("ModelInterpretationContext should be the one supplied to makeInstance",
                    mockMic, micValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Expected private fields 'context' and 'interpretationContext' to exist: " + e);
        }
    }
}
