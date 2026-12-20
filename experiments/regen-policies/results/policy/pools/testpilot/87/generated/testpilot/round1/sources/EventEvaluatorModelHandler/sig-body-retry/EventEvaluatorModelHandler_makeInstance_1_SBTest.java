package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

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

        // Additionally verify that the internal 'context' field (declared in the superclass) was set correctly
        try {
            // The 'context' field is defined in ModelHandlerBase, not directly in EventEvaluatorModelHandler
            Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("The handler's context should be the one supplied to makeInstance",
                    mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking the context field: " + e);
        }
    }
}
