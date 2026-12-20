package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerBase;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultProcessor_instantiateHandler_9_SBTest {

    // -------------------------------------------------------------------------
    // Helper handler implementations
    // -------------------------------------------------------------------------

    /**
     * Handler that has a constructor accepting only a {@link Context}.
     */
    public static class DummyHandler extends ModelHandlerBase {
        public final Context capturedContext;

        public DummyHandler(Context ctx) {
            super(ctx);
            this.capturedContext = ctx;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for the test
        }
    }

    /**
     * Handler that has **no** constructor matching the signatures that
     * {@code DefaultProcessor.instantiateHandler} looks for.
     * <p>
     * It deliberately defines a constructor with a different signature
     * (String) so that the processor cannot find a suitable one.
     */
    public static class NoConstructorHandler extends ModelHandlerBase {
        public NoConstructorHandler(String ignored) {
            // we still need to call the super‑constructor; passing null is fine for the test
            super(null);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for the test
        }
    }

    // -------------------------------------------------------------------------
    // The single test method
    // -------------------------------------------------------------------------

    @Test
    public void testInstantiateHandler() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mocked Context, ModelInterpretationContext and a spied DefaultProcessor
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // DefaultProcessor requires a Context and a ModelInterpretationContext in its ctor
        DefaultProcessor processor = Mockito.spy(new DefaultProcessor(mockContext, mockMic));
        // setContext is still required because ContextAwareBase stores it separately
        processor.setContext(mockContext);

        // -----------------------------------------------------------------
        // 1) Successful instantiation when a (Context) constructor exists
        // -----------------------------------------------------------------
        ModelHandlerBase handler = processor.instantiateHandler(DummyHandler.class);
        assertNotNull("Handler should be instantiated", handler);
        assertTrue("Handler should be of type DummyHandler", handler instanceof DummyHandler);
        DummyHandler dummy = (DummyHandler) handler;
        assertSame("The Context passed to the constructor must be the processor's context",
                mockContext, dummy.capturedContext);

        // -----------------------------------------------------------------
        // 2) Failure path – no suitable constructor → null and error logged
        // -----------------------------------------------------------------
        ModelHandlerBase failed = processor.instantiateHandler(NoConstructorHandler.class);
        assertNull("Handler should be null when no suitable constructor is found", failed);

        // Verify that addError was invoked with a message containing the class name
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(processor, Mockito.atLeastOnce()).addError(captor.capture());
        String loggedMessage = captor.getAllValues().stream()
                .filter(msg -> msg.contains("Failed to find suitable constructor"))
                .findFirst()
                .orElse(null);
        assertThat("Processor should log an error about missing constructor",
                loggedMessage, notNullValue());
        assertThat(loggedMessage, containsString(NoConstructorHandler.class.getName()));
    }
}
