package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be a StatusListenerModelHandler",
                handler instanceof StatusListenerModelHandler);

        // The handler should be ContextAware and hold the same Context that was supplied
        assertTrue("Handler should implement ContextAware", handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame("Handler's context must be the one supplied to makeInstance",
                mockContext, ca.getContext());
    }
}
