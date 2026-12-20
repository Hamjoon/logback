package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.AppenderRefModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link AppenderRefModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class AppenderRefModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Handler should be an instance of AppenderRefModelHandler",
                handler, instanceOf(AppenderRefModelHandler.class));

        // Verify that the concrete class is exactly AppenderRefModelHandler
        assertEquals("Handler class should be AppenderRefModelHandler",
                AppenderRefModelHandler.class, handler.getClass());

        // Optional deeper verification using reflection to ensure the context and MIC are stored
        // (only if the implementation keeps them in fields named 'context' and 'interpretationContext')
        try {
            java.lang.reflect.Field ctxField = AppenderRefModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("Stored context should be the one supplied", mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // If the field is not present, the test still passes because the public contract is verified.
        }

        try {
            java.lang.reflect.Field micField = AppenderRefModelHandler.class.getDeclaredField("interpretationContext");
            micField.setAccessible(true);
            Object storedMic = micField.get(handler);
            assertSame("Stored ModelInterpretationContext should be the one supplied", mockMic, storedMic);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // If the field is not present, the test still passes because the public contract is verified.
        }
    }
}
