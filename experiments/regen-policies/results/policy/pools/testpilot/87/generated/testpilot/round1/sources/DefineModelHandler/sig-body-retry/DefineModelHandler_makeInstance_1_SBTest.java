package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefineModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class DefineModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = org.mockito.Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be a DefineModelHandler",
                handler instanceof DefineModelHandler);

        // Use reflection to verify that the internal Context field was set correctly.
        // The field name in DefineModelHandler is assumed to be 'context' (as used in the source comment).
        Field contextField = DefineModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The context stored in the handler should be the one supplied to makeInstance",
                mockContext, actualContext);
    }
}
