package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        Object handler = ShutdownHookModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ShutdownHookModelHandler",
                handler instanceof ShutdownHookModelHandler);

        // Verify that the internal 'context' field of the handler is the same instance we passed in.
        // The field is defined in a superclass (ContextAwareBase), so we need to walk the class hierarchy.
        Field contextField = null;
        Class<?> clazz = handler.getClass();
        while (clazz != null) {
            try {
                contextField = clazz.getDeclaredField("context");
                break; // found it
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass(); // continue searching up the hierarchy
            }
        }
        assertNotNull("The 'context' field should exist in the class hierarchy", contextField);
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The handler's context field should reference the supplied Context",
                mockContext, actualContext);
    }
}
