package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        Object result = StatusListenerModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the result must be a non‑null instance of StatusListenerModelHandler
        assertNotNull("makeInstance should not return null", result);
        assertTrue("Result should be an instance of StatusListenerModelHandler",
                result instanceof StatusListenerModelHandler);

        // Verify that the handler holds the same Context that was supplied
        // The 'context' field is declared in the superclass (ModelHandlerBase)
        Field contextField = StatusListenerModelHandler.class.getSuperclass()
                .getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(result);
        assertSame("Handler's context should be the same as the one passed in",
                mockContext, actualContext);
    }
}
