package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefaultProcessor_instantiateHandler_9_STest {

    /**
     * A minimal concrete {@link ModelHandlerBase} implementation used for testing.
     */
    public static class DummyHandler extends ModelHandlerBase {
        @Override
        public void handle(Model model) {
            // No‑op for test purposes
        }
    }

    @Test
    public void testInstantiateHandler() {
        // Arrange: create a processor and inject a mock Context
        DefaultProcessor processor = new DefaultProcessor();
        Context mockContext = Mockito.mock(Context.class);
        processor.setContext(mockContext);

        // Act: ask the processor to instantiate the dummy handler
        ModelHandlerBase handler = processor.instantiateHandler(DummyHandler.class);

        // Assert: the handler is created, is of the expected type and receives the same Context
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of DummyHandler", handler instanceof DummyHandler);
        assertSame("Handler's context should be the same as the processor's context",
                mockContext, handler.getContext());
    }
}
