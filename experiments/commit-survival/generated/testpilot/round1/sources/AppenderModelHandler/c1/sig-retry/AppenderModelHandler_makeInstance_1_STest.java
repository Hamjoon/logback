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
 */
public class AppenderModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handlerBase = AppenderModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object must be a non‑null AppenderModelHandler
        assertNotNull("makeInstance should not return null", handlerBase);
        assertTrue("Returned handler should be an instance of AppenderModelHandler",
                handlerBase instanceof AppenderModelHandler);

        // Cast to the concrete type for further inspection
        AppenderModelHandler handler = (AppenderModelHandler) handlerBase;

        // Verify that the handler reports the correct supported model class.
        // The current implementation returns Model.class, so we assert that.
        assertEquals("AppenderModelHandler should support Model",
                Model.class, handler.getSupportedModelClass());

        // Verify that the internal Context field was set to the mock we passed
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler's context field should be the mockContext supplied",
                mockContext, actualContext);

        // Verify that the internal ModelInterpretationContext field was set correctly
        Field micField = ModelHandlerBase.class.getDeclaredField("mic");
        micField.setAccessible(true);
        Object actualMic = micField.get(handler);
        assertSame("Handler's mic field should be the mockMic supplied",
                mockMic, actualMic);
    }
}
