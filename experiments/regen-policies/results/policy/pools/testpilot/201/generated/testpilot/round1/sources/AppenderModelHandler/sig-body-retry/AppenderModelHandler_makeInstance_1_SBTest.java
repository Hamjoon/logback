package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code AppenderModelHandler.makeInstance}.
 */
public class AppenderModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Act: invoke the static factory method (the ModelInterpretationContext argument
        // is not needed for this test, so we pass {@code null})
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(mockContext, null);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of AppenderModelHandler",
                handler instanceof AppenderModelHandler);

        // Cast to the concrete type to inspect its state
        AppenderModelHandler concreteHandler = (AppenderModelHandler) handler;

        // The handler should retain the Context that was supplied
        assertSame("Handler should keep the supplied Context",
                mockContext, concreteHandler.getContext());
    }
}
