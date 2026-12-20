package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class NOPSiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an instance of NOPSiftModelHandler",
                handler instanceof NOPSiftModelHandler);

        // The handler extends ModelHandlerBase which holds the context and interpretation context
        // Verify that those fields have been correctly set (using reflection to avoid relying on getters)

        // Verify 'context' field
        Field contextField = handler.getClass().getSuperclass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the same instance passed to makeInstance",
                mockContext, actualContext);

        // Verify 'interpretationContext' field
        Field icField = handler.getClass().getSuperclass().getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object actualIC = icField.get(handler);
        assertSame("InterpretationContext field should be the same instance passed to makeInstance",
                mockIC, actualIC);
    }
}
