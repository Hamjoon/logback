package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SerializeModelModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler must be non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of SerializeModelModelHandler",
                handler instanceof SerializeModelModelHandler);

        // Use reflection to verify that the internal fields were correctly set
        // (the fields are package‑private in the actual Logback source, but we guard against
        // possible private visibility by using reflection)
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
