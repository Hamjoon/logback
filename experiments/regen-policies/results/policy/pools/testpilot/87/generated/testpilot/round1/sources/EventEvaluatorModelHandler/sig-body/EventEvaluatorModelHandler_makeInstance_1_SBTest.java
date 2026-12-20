package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an EventEvaluatorModelHandler",
                handler instanceof EventEvaluatorModelHandler);

        // Additionally verify that the internal 'context' field was set correctly
        try {
            java.lang.reflect.Field ctxField = EventEvaluatorModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("The handler's context should be the one supplied to makeInstance",
                    mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking the context field: " + e);
        }
    }
}
