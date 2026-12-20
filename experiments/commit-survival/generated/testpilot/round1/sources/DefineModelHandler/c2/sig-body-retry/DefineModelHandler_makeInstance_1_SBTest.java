package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DefineModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class DefineModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is non‑null, of the correct type and holds the supplied context
        assertNotNull("Handler should not be null", handler);
        assertSame("Handler should retain the supplied Context", mockContext, handler.getContext());

        // Verify that the handler is indeed a DefineModelHandler (sanity check)
        assertTrue("Handler should be an instance of DefineModelHandler", handler instanceof DefineModelHandler);
    }
}
