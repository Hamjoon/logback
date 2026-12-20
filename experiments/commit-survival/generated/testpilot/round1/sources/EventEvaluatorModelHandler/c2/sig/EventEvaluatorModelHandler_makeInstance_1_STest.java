package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(mockContext, mockMic);

        // Assert: basic contract checks
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of EventEvaluatorModelHandler",
                handler instanceof EventEvaluatorModelHandler);
        assertSame("Handler must retain the supplied Context", mockContext, handler.getContext());
        assertSame("Handler must retain the supplied ModelInterpretationContext",
                mockMic, handler.getInterpretationContext());

        // The handler should have a non‑null nested component registry
        assertNotNull("NestedComponentRegistry must be initialised", handler.getNestedComponentRegistry());
        assertTrue("NestedComponentRegistry should be a DefaultNestedComponentRegistry",
                handler.getNestedComponentRegistry() instanceof DefaultNestedComponentRegistry);

        // Verify that the registry knows about EventEvaluatorModel (the exact API is package‑private,
        // so we use reflection to inspect the internal map of the DefaultNestedComponentRegistry)
        try {
            java.lang.reflect.Field mapField = DefaultNestedComponentRegistry.class
                    .getDeclaredField("nestedComponentModelClassMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<Class<?>, Class<?>> map = (java.util.Map<Class<?>, Class<?>>) mapField.get(handler.getNestedComponentRegistry());
            assertTrue("Registry must contain a mapping for EventEvaluatorModel",
                    map.containsKey(EventEvaluatorModel.class));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify registry contents due to reflection error: " + e.getMessage());
        }
    }
}
