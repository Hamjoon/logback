package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is not null and of the expected concrete type
        assertNotNull("Factory method returned null", handler);
        assertTrue("Returned handler is not an EventEvaluatorModelHandler",
                handler instanceof EventEvaluatorModelHandler);

        // Additionally verify that the internal context reference points to the supplied mock
        try {
            java.lang.reflect.Field ctxField = EventEvaluatorModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("Handler's context does not match the supplied context", mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access EventEvaluatorModelHandler.context field: " + e.getMessage());
        }
    }
}
