package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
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
        // Arrange – a mock Context and a processor that uses it
        Context mockContext = Mockito.mock(Context.class);
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);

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
    }
}
