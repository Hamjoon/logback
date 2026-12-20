package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code ShutdownHookModelHandler.makeInstance}.
 */
public class ShutdownHookModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected type
        assertNotNull("Factory should not return null", handler);
        assertTrue("Factory should return a ShutdownHookModelHandler",
                handler instanceof ShutdownHookModelHandler);

        // Use reflection to verify that the handler holds the same Context instance that we passed in.
        // The 'context' field is declared in the superclass ModelHandlerBase, not directly in
        // ShutdownHookModelHandler, so we obtain it from the superclass.
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object fieldValue = contextField.get(handler);
        assertSame("Handler should retain the supplied Context", mockContext, fieldValue);
    }
}
