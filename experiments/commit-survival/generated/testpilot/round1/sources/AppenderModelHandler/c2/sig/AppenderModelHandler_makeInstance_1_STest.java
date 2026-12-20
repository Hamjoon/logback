package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link AppenderModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 * The test verifies that the factory method returns a correctly initialised
 * {@link AppenderModelHandler} instance: the returned object is of the expected type,
 * the {@code Context} and {@code ModelInterpretationContext} supplied to the factory
 * are stored inside the handler, and the handler's model is an {@link AppenderModel}
 * instance.
 */
public class AppenderModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of AppenderModelHandler",
                handler instanceof AppenderModelHandler);

        // Use reflection to inspect the protected fields defined in ModelHandlerBase
        // (context, mic, and model). These fields are not public, so we access them
        // directly for verification purposes.

        // 1. Verify the stored Context
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Stored context must be the same instance passed to makeInstance",
                mockContext, storedContext);

        // 2. Verify the stored ModelInterpretationContext
        Field micField = ModelHandlerBase.class.getDeclaredField("mic");
        micField.setAccessible(true);
        Object storedMic = micField.get(handler);
        assertSame("Stored ModelInterpretationContext must be the same instance passed to makeInstance",
                mockMic, storedMic);

        // 3. Verify the model created for the handler
        Field modelField = ModelHandlerBase.class.getDeclaredField("model");
        modelField.setAccessible(true);
        Object storedModel = modelField.get(handler);
        assertNotNull("Model should be instantiated", storedModel);
        assertTrue("Model should be an instance of AppenderModel",
                storedModel instanceof AppenderModel);
    }
}
