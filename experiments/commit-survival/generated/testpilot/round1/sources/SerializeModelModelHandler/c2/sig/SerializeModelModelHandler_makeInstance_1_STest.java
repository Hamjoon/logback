package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code SerializeModelModelHandler.makeInstance}.
 */
public class SerializeModelModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock Context and ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler is correctly created
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of SerializeModelModelHandler",
                handler instanceof SerializeModelModelHandler);

        // Cast to the concrete type to inspect its state
        SerializeModelModelHandler concreteHandler = (SerializeModelModelHandler) handler;

        // The handler must retain the Context we passed in
        assertSame("Handler should hold the supplied Context", mockContext, concreteHandler.getContext());

        // The handler must be configured to handle SerializeModelModel elements
        assertEquals("Handler should be associated with SerializeModelModel class",
                SerializeModelModel.class, concreteHandler.getModelClass());
    }
}
