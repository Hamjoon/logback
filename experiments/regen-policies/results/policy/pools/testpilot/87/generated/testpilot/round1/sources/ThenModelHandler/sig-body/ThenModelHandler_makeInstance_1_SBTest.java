package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ThenModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);

        // Additionally verify that the handler holds the same Context instance that was supplied.
        // ModelHandlerBase stores the context in a protected field named 'context'.
        try {
            java.lang.reflect.Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("Handler's context should be the same instance passed to makeInstance",
                    mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'context' field via reflection: " + e);
        }
    }
}
