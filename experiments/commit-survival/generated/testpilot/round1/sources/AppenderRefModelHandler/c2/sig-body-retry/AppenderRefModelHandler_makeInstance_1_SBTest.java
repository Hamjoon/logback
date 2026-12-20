package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.AppenderRefModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code AppenderRefModelHandler.makeInstance}
 * to ensure it creates an {@link AppenderRefModelHandler} with the supplied
 * {@link Context}.
 */
public class AppenderRefModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of AppenderRefModelHandler",
                handler instanceof AppenderRefModelHandler);

        // Verify that the handler retained the supplied Context.
        // The Context field is defined in the superclass ModelHandlerBase as a protected member.
        Field contextField = handler.getClass().getSuperclass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler should store the Context passed to makeInstance", mockContext, storedContext);
    }
}
