package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link AppenderRefModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class AppenderRefModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(AppenderRefModelHandler.class));

        // The handler should retain the Context that was supplied.
        // AppenderRefModelHandler (via ModelHandlerBase) implements ContextAwareBase,
        // therefore it exposes getContext().
        Context returnedContext = ((AppenderRefModelHandler) handler).getContext();
        assertSame("Handler should keep the supplied Context instance", mockContext, returnedContext);
    }
}
