package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefineModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of DefineModelHandler", handler instanceof DefineModelHandler);
        assertTrue("Handler should implement LifeCycle", handler instanceof LifeCycle);

        // Use reflection to verify that the internal context field was set correctly
        Field contextField = DefineModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The internal context should be the one supplied to makeInstance", mockContext, actualContext);
    }
}
