package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        Object handler = AppenderModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object must be non‑null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of AppenderModelHandler",
                handler instanceof AppenderModelHandler);

        // The handler extends ModelHandlerBase which holds the context and mic fields.
        // Verify that those fields were correctly set by the factory method.
        Class<?> baseClass = handler.getClass().getSuperclass(); // ModelHandlerBase
        Field contextField = baseClass.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the same instance passed to makeInstance",
                mockContext, actualContext);

        Field micField = baseClass.getDeclaredField("mic");
        micField.setAccessible(true);
        Object actualMic = micField.get(handler);
        assertSame("ModelInterpretationContext field should be the same instance passed to makeInstance",
                mockMic, actualMic);

        // Additionally, verify that the handler implements LifeCycle (a typical contract for handlers)
        assertTrue("Handler should implement LifeCycle", handler instanceof LifeCycle);
    }
}
