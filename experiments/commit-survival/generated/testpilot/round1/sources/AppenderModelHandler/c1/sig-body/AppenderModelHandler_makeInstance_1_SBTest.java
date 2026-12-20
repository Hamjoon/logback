package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of AppenderModelHandler",
                handler instanceof AppenderModelHandler);

        // Assert: the handler's internal context field should reference the supplied context
        try {
            // The context field is declared in the superclass (ModelHandlerBase)
            java.lang.reflect.Field contextField = handler.getClass()
                    .getSuperclass()
                    .getDeclaredField("context");
            contextField.setAccessible(true);
            Object actualContext = contextField.get(handler);
            assertSame("Handler's context should be the same as the supplied context",
                    mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access the context field via reflection: " + e.getMessage());
        }
    }
}
