package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefaultProcessor_instantiateHandler_9_STest {

    /**
     * Verify that {@link DefaultProcessor#instantiateHandler(Class)} creates a new handler,
     * injects the processor's {@link Context} into it and returns the instance.
     */
    @Test
    public void testInstantiateHandler() {
        // arrange – a mock Context and a processor that uses it
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);
        // the processor also stores the context via ContextAwareBase, so we set it explicitly
        processor.setContext(mockContext);

        // act – ask the processor to instantiate our dummy handler
        ModelHandlerBase handler = processor.instantiateHandler(DummyHandler.class);

        // assert – a non‑null handler of the expected type is returned
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of DummyHandler", handler instanceof DummyHandler);

        // assert – the handler's context must be the same as the processor's context
        assertSame("Handler's context must be the processor's context", mockContext, handler.getContext());
    }

    /**
     * Simple concrete {@link ModelHandlerBase} implementation used for the test.
     * It does not add any behaviour – we only need it to be instantiable and to inherit
     * the {@code setContext/getContext} logic from {@link ch.qos.logback.core.spi.ContextAwareBase}.
     */
    public static class DummyHandler extends ModelHandlerBase {
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op for test purposes
        }
    }
}
