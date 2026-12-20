package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SerializeModelModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of SerializeModelModelHandler",
                handler instanceof SerializeModelModelHandler);

        // Assert: the internal Context field of the handler is the same instance we passed in
        // The 'context' field is declared in the superclass ModelHandlerBase
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The handler should retain the supplied Context instance", mockContext, actualContext);
    }
}
