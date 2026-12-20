package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefaultProcessor_instantiateHandler_9_STest {

    /**
     * Verify that {@link DefaultProcessor#instantiateHandler(Class)} correctly creates an instance of the
     * supplied {@link ModelHandlerBase} subclass, injects the processor's {@link Context} into it and returns it.
     */
    @Test
    public void testInstantiateHandler() {
        // Arrange – a mock Context and a mock ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // DefaultProcessor does not have a no‑arg constructor; use the constructor that accepts
        // a Context and a ModelInterpretationContext.
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Act – ask the processor to instantiate our dummy handler
        ModelHandlerBase handler = processor.instantiateHandler(DummyHandler.class);

        // Assert – the handler is created, of the right type and carries the same Context
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of DummyHandler", handler instanceof DummyHandler);
        assertSame("Handler's context should be the same as processor's context",
                mockContext, handler.getContext());
    }

    /**
     * Simple concrete {@link ModelHandlerBase} implementation used only for testing.
     */
    public static class DummyHandler extends ModelHandlerBase {
        // No additional behaviour required – we only need a concrete class that can be instantiated.

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // Empty implementation for test purposes.
        }
    }
}
