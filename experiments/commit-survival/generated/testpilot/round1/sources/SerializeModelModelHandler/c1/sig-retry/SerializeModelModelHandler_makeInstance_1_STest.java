package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SerializeModelModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);

        // Load the ModelInterpretationContext class reflectively (it may be absent at compile‑time)
        Class<?> micClass = Class.forName("ch.qos.logback.core.model.ModelInterpretationContext");
        Object mockMic = Mockito.mock(micClass);

        // Act: invoke the static factory method via reflection
        Method makeInstance = SerializeModelModelHandler.class.getMethod("makeInstance", Context.class, micClass);
        Object handler = makeInstance.invoke(null, mockContext, mockMic);

        // Assert: the handler must be non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of SerializeModelModelHandler",
                handler instanceof SerializeModelModelHandler);

        // Use reflection to verify that the internal fields were correctly set
        Field contextField = SerializeModelModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler should retain the supplied Context", mockContext, actualContext);

        Field micField = SerializeModelModelHandler.class.getDeclaredField("mic");
        micField.setAccessible(true);
        Object actualMic = micField.get(handler);
        assertSame("Handler should retain the supplied ModelInterpretationContext", mockMic, actualMic);
    }
}
