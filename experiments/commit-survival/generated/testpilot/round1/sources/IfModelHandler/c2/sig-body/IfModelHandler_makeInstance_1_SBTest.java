package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = org.mockito.Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // Assert: the handler holds the same Context instance that was supplied
        // The Context field is declared in ModelHandlerBase (protected), so we access it via reflection
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler should store the supplied Context", mockContext, storedContext);
    }
}
