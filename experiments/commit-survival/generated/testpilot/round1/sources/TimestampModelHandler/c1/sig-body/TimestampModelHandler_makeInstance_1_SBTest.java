package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link TimestampModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class TimestampModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object should be a non‑null TimestampModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Handler should be an instance of TimestampModelHandler",
                handler, instanceOf(TimestampModelHandler.class));

        // Optional deeper check: verify that the handler holds the same Context instance.
        // TimestampModelHandler inherits the Context field from ModelHandlerBase (via ContextAwareBase).
        // Use reflection to read the protected 'context' field.
        try {
            java.lang.reflect.Field ctxField = TimestampModelHandler.class.getSuperclass()
                    .getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("Handler should store the Context passed to makeInstance",
                    mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal structure changes, fail the test to surface the regression.
            fail("Unable to verify stored Context via reflection: " + e);
        }
    }
}
