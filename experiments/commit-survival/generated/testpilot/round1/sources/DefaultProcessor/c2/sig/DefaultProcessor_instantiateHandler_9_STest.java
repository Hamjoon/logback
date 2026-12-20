package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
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
        // no‑arg constructor required for reflection
        public TestHandler() {
        }
    }

    @Test
    public void testInstantiateHandler() {
        // Arrange – create a mock Context and a DefaultProcessor with that context
        Context mockContext = Mockito.mock(Context.class);
        DefaultProcessor processor = new DefaultProcessor();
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
