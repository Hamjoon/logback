package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a mock for the required Context argument.
        Context mockContext = Mockito.mock(Context.class);

        // Act: invoke the static factory method. The ModelInterpretationContext argument
        // is not needed for this test – we can safely pass null because the method
        // accepts a reference type.
        Object handler = AppenderModelHandler.makeInstance(mockContext, null);

        // Assert: the returned object must be non‑null and of the expected type.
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
        // Since we passed null for the ModelInterpretationContext, the field should be null.
        assertNull("ModelInterpretationContext field should be null when null is passed",
                actualMic);

        // Additionally, verify that the handler implements LifeCycle (a typical contract for handlers)
        assertTrue("Handler should implement LifeCycle", handler instanceof LifeCycle);
    }
}
