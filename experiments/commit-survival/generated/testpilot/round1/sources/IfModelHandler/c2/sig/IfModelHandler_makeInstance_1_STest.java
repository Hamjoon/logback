package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler must be non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // Use reflection to verify that the internal fields were correctly initialised
        // (ModelHandlerBase defines a protected 'context' field)
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The handler's context field must be the same instance passed to makeInstance",
                mockContext, actualContext);

        // (ModelHandlerBase also defines a protected 'ic' field for the interpretation context)
        Field icField = ModelHandlerBase.class.getDeclaredField("ic");
        icField.setAccessible(true);
        Object actualIc = icField.get(handler);
        assertSame("The handler's ModelInterpretationContext field must be the same instance passed to makeInstance",
                mockIc, actualIc);
    }
}
