package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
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
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of StatusListenerModelHandler",
                handler instanceof StatusListenerModelHandler);

        // Additionally verify that the internal context field (declared in ModelHandlerBase) was set
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The internal context should be the same instance passed to makeInstance",
                mockContext, actualContext);
    }
}
