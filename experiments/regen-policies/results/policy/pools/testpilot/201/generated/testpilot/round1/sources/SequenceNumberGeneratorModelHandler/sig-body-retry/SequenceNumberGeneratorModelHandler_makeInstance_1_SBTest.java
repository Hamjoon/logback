package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SequenceNumberGeneratorModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class SequenceNumberGeneratorModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object must be a non‑null instance of SequenceNumberGeneratorModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be a SequenceNumberGeneratorModelHandler",
                handler instanceof SequenceNumberGeneratorModelHandler);

        // Additionally verify that the internal Context field is the same instance we passed in.
        // The field is named 'context' in the superclass ModelHandlerBase.
        Field contextField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler should retain the supplied Context instance", mockContext, actualContext);
    }
}
