package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class TimestampModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase baseHandler = TimestampModelHandler.makeInstance(mockContext, mockMic);

        // The returned handler must be a TimestampModelHandler
        assertNotNull("Handler should not be null", baseHandler);
        assertThat("Handler should be a TimestampModelHandler",
                baseHandler, instanceOf(TimestampModelHandler.class));

        // Cast to the concrete type to inspect its internal state
        TimestampModelHandler handler = (TimestampModelHandler) baseHandler;

        // Use reflection to obtain the private 'action' field
        Field actionField = TimestampModelHandler.class.getDeclaredField("action");
        actionField.setAccessible(true);
        Action action = (Action) actionField.get(handler);

        // Verify the action
        assertNotNull("Action should not be null", action);
        assertThat("Action should be a TimestampAction",
                action, instanceOf(TimestampAction.class));

        // Verify that the action received the same Context that was supplied
        assertSame("Action should have the same Context as supplied",
                mockContext, action.getContext());
    }
}
