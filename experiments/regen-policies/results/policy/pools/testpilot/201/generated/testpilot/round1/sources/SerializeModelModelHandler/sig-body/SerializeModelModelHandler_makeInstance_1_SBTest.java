package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SerializeModelModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class SerializeModelModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of SerializeModelModelHandler",
                handler instanceof SerializeModelModelHandler);
    }
}
