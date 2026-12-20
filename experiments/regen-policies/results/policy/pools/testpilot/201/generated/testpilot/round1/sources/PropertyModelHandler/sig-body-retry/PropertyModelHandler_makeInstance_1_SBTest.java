package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class PropertyModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and is of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of PropertyModelHandler",
                handler instanceof PropertyModelHandler);

        // Verify that the handler retained the supplied Context.
        // ModelHandlerBase (the superclass of PropertyModelHandler) provides a public getter for the context.
        Context storedContext = handler.getContext();
        assertSame("Handler should store the supplied Context", mockContext, storedContext);
    }
}
