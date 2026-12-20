package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link TimestampModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class TimestampModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler is not null and of the expected type
        assertNotNull("Handler should not be null", handler);
        assertThat(handler, instanceOf(TimestampModelHandler.class));

        // The handler should have a TimestampAction attached
        Action action = handler.getAction();
        assertNotNull("Action should not be null", action);
        assertThat(action, instanceOf(TimestampAction.class));

        // The action's scope should be LOCAL (the default for TimestampAction)
        assertEquals("Action scope should be LOCAL", Scope.LOCAL, action.getScope());

        // The action should have received the same Context that was passed to makeInstance
        assertSame("Action should have the same Context as supplied", mockContext, action.getContext());
    }
}
