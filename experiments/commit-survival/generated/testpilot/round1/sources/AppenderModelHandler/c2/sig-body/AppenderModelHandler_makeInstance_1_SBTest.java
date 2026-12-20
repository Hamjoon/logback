package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mock collaborators
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = org.mockito.Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        Object handler = AppenderModelHandler.makeInstance(mockContext, mockMic);

        // Assert: a non‑null handler of the correct type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an AppenderModelHandler",
                handler instanceof AppenderModelHandler);

        // Assert: the handler holds the same Context that was supplied
        // The 'context' field is declared in ModelHandlerBase (the superclass)
        Field contextField = AppenderModelHandler.class.getSuperclass()
                .getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler's context should be the one passed to makeInstance",
                mockContext, actualContext);
    }
}
