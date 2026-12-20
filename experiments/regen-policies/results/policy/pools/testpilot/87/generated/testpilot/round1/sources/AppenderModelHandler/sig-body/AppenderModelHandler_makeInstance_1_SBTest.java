package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code AppenderModelHandler.makeInstance}.
 */
public class AppenderModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase result = AppenderModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the result must be a non‑null AppenderModelHandler with the same context
        assertNotNull("makeInstance should not return null", result);
        assertThat("Result should be an instance of AppenderModelHandler",
                result, instanceOf(AppenderModelHandler.class));

        // Cast to the concrete type to inspect its state
        AppenderModelHandler handler = (AppenderModelHandler) result;
        assertSame("The handler must retain the Context supplied to makeInstance",
                mockContext, handler.getContext());
    }
}
