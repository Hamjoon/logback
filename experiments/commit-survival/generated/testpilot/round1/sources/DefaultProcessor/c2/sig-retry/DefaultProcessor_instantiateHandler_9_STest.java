package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefaultProcessor_instantiateHandler_9_STest {

    /**
     * Simple {@link ModelHandlerBase} implementation that allows us to verify that
     * {@link DefaultProcessor#instantiateHandler(Class)} creates an instance and
     * injects the processor's {@link Context} into it.
     */
    public static class TestHandler extends ModelHandlerBase {
        // No‑arg constructor required for reflection; we pass a temporary null Context.
        public TestHandler() {
            super(null);
        }

        // Minimal implementation of the abstract method.
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for the purpose of the test
        }
    }

    @Test
    public void testInstantiateHandler() {
        // Arrange – create mocks for Context and ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // DefaultProcessor does not have a no‑arg constructor; use the one that accepts
        // a Context and a ModelInterpretationContext.
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);
        // Ensure the processor's context is the mock we created (the constructor already does this,
        // but we keep the call for clarity and in case the implementation changes).
        processor.setContext(mockContext);

        // Act – ask the processor to instantiate our test handler class
        ModelHandlerBase handler = processor.instantiateHandler(TestHandler.class);

        // Assert – a non‑null handler of the expected type is returned
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of TestHandler",
                handler instanceof TestHandler);

        // The handler must have received the same Context that the processor holds
        assertEquals("Handler's context must be the processor's context",
                mockContext, ((ContextAwareBase) handler).getContext());
    }
}
