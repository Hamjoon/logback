package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests the static {@code makeInstance} factory method of {@link EventEvaluatorModelHandler}.
 */
public class EventEvaluatorModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the factory method
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Handler should be an instance of EventEvaluatorModelHandler",
                handler, instanceOf(EventEvaluatorModelHandler.class));

        // Optional sanity check: the handler should retain the supplied context.
        // Since EventEvaluatorModelHandler does not expose a public getter for the context,
        // we verify via reflection.
        try {
            java.lang.reflect.Field ctxField = EventEvaluatorModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("The stored context should be the one supplied to makeInstance",
                    mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the implementation changes and the field is not present, fail the test.
            fail("Unable to verify stored context via reflection: " + e);
        }
    }
}
