package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Unit test for {@link InsertFromJNDIModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that the static factory method returns a non‑null handler of the expected
 * concrete type and that the supplied {@link Context} and {@link ModelInterpretationContext}
 * are correctly stored inside the created handler (checked via reflection because the fields
 * are protected in the superclass).
 */
public class InsertFromJNDIModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        Object handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler must be non‑null and of the concrete type InsertFromJNDIModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(InsertFromJNDIModelHandler.class));

        // The concrete handler extends ModelHandlerBase which holds the Context and
        // ModelInterpretationContext in protected fields named "context" and "modelInterpretationContext".
        // Use reflection to verify that the fields contain the objects we passed in.
        Class<?> superClass = handler.getClass().getSuperclass(); // ModelHandlerBase
        java.lang.reflect.Field ctxField = superClass.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object storedContext = ctxField.get(handler);
        assertSame("Stored Context should be the same instance passed to makeInstance", mockContext, storedContext);

        java.lang.reflect.Field micField = superClass.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object storedMic = micField.get(handler);
        assertSame("Stored ModelInterpretationContext should be the same instance passed to makeInstance",
                mockMic, storedMic);
    }
}
